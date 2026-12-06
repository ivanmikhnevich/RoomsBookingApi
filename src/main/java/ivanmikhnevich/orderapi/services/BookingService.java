package ivanmikhnevich.orderapi.services;

import ivanmikhnevich.orderapi.audit.AuditRecorder;
import ivanmikhnevich.orderapi.config.OfficeProperties;
import ivanmikhnevich.orderapi.constants.AuditConstants;
import ivanmikhnevich.orderapi.dao.*;
import ivanmikhnevich.orderapi.dto.BookingRequest;
import ivanmikhnevich.orderapi.dto.snapshots.BookingSnapshot;
import ivanmikhnevich.orderapi.enums.BookingStatus;
import ivanmikhnevich.orderapi.exceptions.sub_exceptions.ConflictException;
import ivanmikhnevich.orderapi.exceptions.sub_exceptions.ForbiddenException;
import ivanmikhnevich.orderapi.exceptions.sub_exceptions.NotFoundException;
import ivanmikhnevich.orderapi.exceptions.sub_exceptions.UnprocessableEntityException;
import ivanmikhnevich.orderapi.repository.BookingRepository;
import ivanmikhnevich.orderapi.repository.RoomDateOverrideRepository;
import ivanmikhnevich.orderapi.repository.RoomRepository;
import ivanmikhnevich.orderapi.repository.RoomWeeklyHourRepository;
import ivanmikhnevich.orderapi.utils.DateTimeConverter;
import org.springframework.stereotype.Service;

import java.time.*;
import java.util.List;
import java.util.UUID;

@Service
public class BookingService {

    private final BookingRepository bookingRepository;
    private final RoomRepository roomRepository;
    private final RoomWeeklyHourRepository roomWeeklyHoursRepository;
    private final RoomDateOverrideRepository roomDateOverrideRepository;
    private final AuditRecorder auditRecorder;
    private final ZoneId officeZone;

    public BookingService(BookingRepository bookingRepository, RoomRepository roomRepository, RoomWeeklyHourRepository weeklyHoursRepository,
                          RoomDateOverrideRepository dateOverrideRepository, AuditRecorder auditRecorder, OfficeProperties officeProperties) {
        this.bookingRepository = bookingRepository;
        this.roomRepository = roomRepository;
        this.roomWeeklyHoursRepository = weeklyHoursRepository;
        this.roomDateOverrideRepository = dateOverrideRepository;
        this.auditRecorder = auditRecorder;
        this.officeZone = officeProperties.zoneId();
    }

    public Booking getBookingById(UUID id){
        return bookingRepository.findById(id).orElseThrow(NotFoundException::bookingNotFound);
    }

    public Booking getBookingForUser(UUID id, String user, boolean isAdmin){
        Booking booking = bookingRepository.findById(id).orElseThrow(NotFoundException::bookingNotFound);
        if(!booking.getOwnerSubject().equals(user) && !isAdmin) throw new ForbiddenException("You can't watch bookings that made another person.");
        return booking;
    }

    public List<Booking> getAllOwnerBookings(String user, String owner, boolean isAdmin){
        List<Booking> bookings = bookingRepository.findAllByOwnerSubject(owner);
        if (!user.equals(owner) && !isAdmin) {
            throw new ForbiddenException("You can't watch bookings that made another person.");
        }
        if(bookings.isEmpty())throw NotFoundException.bookingNotFound();
        return bookings;
    }

    //No need to check for admin role because of following security config row: .requestMatchers("/admin/**").hasRole("ADMIN")
    public List<Booking> getAllBookings(){
        return bookingRepository.findAll();
    }

    public Booking createBooking(BookingRequest req, String ownerSubject) {
        Room room = roomRepository.findById(req.getRoomId()).orElseThrow(NotFoundException::roomNotFound);

        if(Boolean.FALSE.equals(room.getActive())) throw ConflictException.roomUnavailable();
        if(!req.getStartAt().isBefore(req.getEndAt())) throw UnprocessableEntityException.bookingRuleViolation("Start time couldn't be after end time");
        boolean isOverlapping = bookingRepository.existsOverlappingBooking(room.getId(),
                DateTimeConverter.toLocalDateTime(req.getStartAt(), officeZone),
                DateTimeConverter.toLocalDateTime(req.getEndAt(), officeZone));
        if(isOverlapping) throw ConflictException.roomUnavailable();

        // Checks if requesting time is in the room working hours
        validateWorkingHours(room.getId(),
                DateTimeConverter.toLocalDateTime(req.getStartAt(), officeZone),
                DateTimeConverter.toLocalDateTime(req.getEndAt(), officeZone));

        Booking booking = new Booking();
        booking.setRoom(room);
        booking.setOwnerSubject(ownerSubject);
        booking.setStartAt(DateTimeConverter.toLocalDateTime(req.getStartAt(), officeZone));
        booking.setEndAt(DateTimeConverter.toLocalDateTime(req.getEndAt(), officeZone));
        booking.setAttendees(req.getAttendees());
        booking.setStatus(BookingStatus.CONFIRMED);
        booking.setVersion(0);

        Booking saved = bookingRepository.save(booking);

        auditRecorder.record(AuditConstants.OBJECT_BOOKING, saved.getId(), AuditConstants.ACTION_CREATE,
                ownerSubject, null, BookingSnapshot.of(saved, officeZone)
        );

        return saved;
    }
    private void validateWorkingHours(UUID roomId, LocalDateTime startAt, LocalDateTime endAt) {

        if (!startAt.toLocalDate().equals(endAt.toLocalDate())) throw new RuntimeException("Booking cannot span across multiple days");

        LocalDate localDate = startAt.toLocalDate();
        LocalTime startLocalTime = startAt.toLocalTime();
        LocalTime endLocalTime = endAt.toLocalTime();

        RoomDateOverrideId overrideId = new RoomDateOverrideId(roomId, localDate);
        var dateOverrideOpt = roomDateOverrideRepository.findById(overrideId);

        if (dateOverrideOpt.isPresent()) {
            RoomDateOverride override = dateOverrideOpt.get();

            if (Boolean.TRUE.equals(override.getClosed())) throw ConflictException.roomUnavailable();

            if (override.getOpenTime() != null && override.getCloseTime() != null) {
                if (startLocalTime.isBefore(override.getOpenTime()) || endLocalTime.isAfter(override.getCloseTime())) {
                    throw UnprocessableEntityException.outsideWorkingHours();
                }
                return;
            }
        }

        short dayOfWeek = (short) localDate.getDayOfWeek().getValue();

        var weeklyHourId = new RoomWeeklyHourId(roomId, dayOfWeek);
        RoomWeeklyHour weeklyHours = roomWeeklyHoursRepository.findById(weeklyHourId.getRoomId()).orElseThrow(() -> new RuntimeException("No working hours configured for this day"));

        if (Boolean.TRUE.equals(weeklyHours.getClosed())) {
            throw new RuntimeException("Room is closed on this day of week");
        }

        if (weeklyHours.getOpenTime() == null || weeklyHours.getCloseTime() == null) {
            throw new RuntimeException("Working hours are not set correctly");
        }

        if (startLocalTime.isBefore(weeklyHours.getOpenTime()) || endLocalTime.isAfter(weeklyHours.getCloseTime())) {
            throw new RuntimeException("Booking time is outside of room working hours (weekly schedule)");
        }
    }

    public Booking postponeBooking(UUID bookingId, UUID roomId, OffsetDateTime startAt, OffsetDateTime endAt, Integer expectedVersion, String user, boolean isAdmin) {
        Booking postponeBooking = bookingRepository.findById(bookingId).orElseThrow(NotFoundException::bookingNotFound);

        if (!isAdmin && !postponeBooking.getOwnerSubject().equals(user)) throw NotFoundException.bookingNotFound();

        Room room = roomRepository.findById(roomId).orElseThrow(NotFoundException::roomNotFound);
        LocalDateTime newBookingStart = DateTimeConverter.toLocalDateTime(startAt, officeZone);
        LocalDateTime newBookingEnd   = DateTimeConverter.toLocalDateTime(endAt, officeZone);

        if (Boolean.FALSE.equals(room.getActive())) throw ConflictException.roomUnavailable();
        if (!expectedVersion.equals(postponeBooking.getVersion())) throw ConflictException.staleBookingVersion();
        if (!LocalDateTime.now(officeZone).isBefore(postponeBooking.getStartAt())) {
            throw ConflictException.bookingAlreadyStarted();
        }
        if (!startAt.isBefore(endAt)) {
            throw UnprocessableEntityException.bookingRuleViolation("Start time couldn't be after end time");
        }
        if (newBookingStart.isBefore(LocalDateTime.now(officeZone))) {
            throw UnprocessableEntityException.bookingRuleViolation("Can't book the room at the moment before current.");
        }
        if (!postponeBooking.getStatus().equals(BookingStatus.CONFIRMED)) {
            throw UnprocessableEntityException.bookingRuleViolation("Cancelled or completed booking can't be postponed");
        }

        validateWorkingHours(roomId, newBookingStart, newBookingEnd);

        boolean isOverlapping = bookingRepository.existsOverlappingBookingForOther(roomId, postponeBooking.getId(), newBookingStart, newBookingEnd);
        if (isOverlapping) throw ConflictException.roomUnavailable();
        if (postponeBooking.getAttendees() == null) throw UnprocessableEntityException.bookingRuleViolation("Can't book a room for none attendees.");
        if (postponeBooking.getAttendees() > room.getCapacity()) {
            throw UnprocessableEntityException.bookingRuleViolation("Too many attendees, room supports only " + room.getCapacity() + " attendees simultaneously");
        }

        BookingSnapshot before = BookingSnapshot.of(postponeBooking, officeZone);

        postponeBooking.setRoom(room);
        postponeBooking.setStartAt(newBookingStart);
        postponeBooking.setEndAt(newBookingEnd);
        Booking saved = bookingRepository.save(postponeBooking);

        BookingSnapshot after = BookingSnapshot.of(postponeBooking, officeZone);

        auditRecorder.record(
                AuditConstants.OBJECT_BOOKING,
                saved.getId(),
                AuditConstants.ACTION_POSTPONE,
                user,
                before,
                after
        );

        return saved;
    }

    public Booking cancelBooking(UUID bookingId, Integer expectedVersion, String user, boolean isAdmin) {
        Booking cancelBooking = bookingRepository.findById(bookingId).orElseThrow(NotFoundException::bookingNotFound);

        if(!cancelBooking.getOwnerSubject().equals(user) && !isAdmin) throw new ForbiddenException("You have no rights to cancel bookings belonged to another users");
        if(cancelBooking.getStatus() == BookingStatus.CANCELLED) return cancelBooking;
        if(!expectedVersion.equals(cancelBooking.getVersion())) throw ConflictException.staleBookingVersion();
        if(cancelBooking.getStatus().equals(BookingStatus.COMPLETED)) throw  UnprocessableEntityException.bookingRuleViolation("Can't cancel completed booking");
        if(!OffsetDateTime.now(officeZone).isBefore(DateTimeConverter.toOffsetDateTime(cancelBooking.getStartAt(), officeZone))) throw ConflictException.bookingAlreadyStarted();

        BookingSnapshot before = BookingSnapshot.of(cancelBooking, officeZone);

        cancelBooking.setStatus(BookingStatus.CANCELLED);
        Booking saved = bookingRepository.save(cancelBooking);

        BookingSnapshot after = BookingSnapshot.of(cancelBooking, officeZone);

        auditRecorder.record(
                AuditConstants.OBJECT_BOOKING,
                saved.getId(),
                AuditConstants.ACTION_POSTPONE,
                user,
                before,
                after
        );

        return saved;
    }
}