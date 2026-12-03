package ivanmikhnevich.orderapi.services;

import ivanmikhnevich.orderapi.config.OfficeProperties;
import ivanmikhnevich.orderapi.dao.*;
import ivanmikhnevich.orderapi.dto.BookingRequest;
import ivanmikhnevich.orderapi.enums.BookingStatus;
import ivanmikhnevich.orderapi.exceptions.sub_exceptions.ConflictException;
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
    private final ZoneId officeZone;

    public BookingService(BookingRepository bookingRepository, RoomRepository roomRepository, RoomWeeklyHourRepository weeklyHoursRepository,
                          RoomDateOverrideRepository dateOverrideRepository, OfficeProperties officeProperties) {
        this.bookingRepository = bookingRepository;
        this.roomRepository = roomRepository;
        this.roomWeeklyHoursRepository = weeklyHoursRepository;
        this.roomDateOverrideRepository = dateOverrideRepository;
        this.officeZone = officeProperties.zoneId();
    }

    public Booking getBookingById(UUID id){
        return bookingRepository.findById(id).orElseThrow(NotFoundException::bookingNotFound);
    }

    public List<Booking> getAllOwnerBookings(String owner){
        List<Booking> bookings = bookingRepository.findAllByOwnerSubject(owner);
        if(bookings.isEmpty())throw NotFoundException.bookingNotFound();
        return bookings;
    }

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

        return bookingRepository.save(booking);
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

    public Booking postponeBooking(UUID bookingId, RoomDateOverrideId roomId, OffsetDateTime startAt, OffsetDateTime endAt, Integer expectedVersion){
        Booking postponedBooking = bookingRepository.findById(bookingId).orElseThrow(NotFoundException::bookingNotFound);
        RoomDateOverride room = roomDateOverrideRepository.findById(roomId).orElseThrow(NotFoundException::roomNotFound);
        LocalDateTime newBookingStart = DateTimeConverter.toLocalDateTime(startAt, officeZone);
        LocalDateTime newBookingEnd = DateTimeConverter.toLocalDateTime(endAt, officeZone);
        LocalTime newStartTime = newBookingStart.toLocalTime();
        LocalTime newEndTime = newBookingEnd.toLocalTime();
        LocalTime roomOpens = room.getOpenTime();
        LocalTime roomCloses = room.getCloseTime();

        if(Boolean.FALSE.equals(room.getRoom().getActive())) throw ConflictException.roomUnavailable();
        if(!expectedVersion.equals(postponedBooking.getVersion())) throw ConflictException.staleBookingVersion();
        if(!OffsetDateTime.now(officeZone).isBefore(DateTimeConverter.toOffsetDateTime(postponedBooking.getStartAt(), officeZone))) throw ConflictException.bookingAlreadyStarted();
        if(!startAt.isBefore(endAt)) throw UnprocessableEntityException.bookingRuleViolation("Start time couldn't be after end time");
        if(newStartTime.isBefore(roomOpens) || newEndTime.isAfter(roomCloses)) throw UnprocessableEntityException.outsideWorkingHours();
        boolean isOverlapping = bookingRepository.existsOverlappingBooking(roomId.getRoomId(), newBookingStart, newBookingEnd);
        if(isOverlapping) throw ConflictException.roomUnavailable();
        if(newBookingStart.isBefore(LocalDateTime.now())) throw UnprocessableEntityException.bookingRuleViolation("Can't book the room at the moment before current.");
        if(!postponedBooking.getStatus().equals(BookingStatus.CONFIRMED)) throw UnprocessableEntityException.bookingRuleViolation("Cancelled or completed booking can't be postponed");
        if(postponedBooking.getAttendees() != null) throw UnprocessableEntityException.bookingRuleViolation("Can't book a room for none attendees.");
        if(postponedBooking.getAttendees() <= room.getRoom().getCapacity()) throw UnprocessableEntityException.bookingRuleViolation("Too many attendees, room supports only " + room.getRoom().getCapacity() + " attendees simultaneously");

        postponedBooking.setStartAt(DateTimeConverter.toLocalDateTime(startAt, officeZone));
        postponedBooking.setEndAt(DateTimeConverter.toLocalDateTime(endAt, officeZone));

        return bookingRepository.save(postponedBooking);
    }

    public Booking cancelBooking(UUID bookingId, Integer expectedVersion) {
        Booking cancelBooking = bookingRepository.findById(bookingId).orElseThrow(NotFoundException::bookingNotFound);

        if(cancelBooking.getStatus() == BookingStatus.CANCELLED) return cancelBooking;
        if(!expectedVersion.equals(cancelBooking.getVersion())) throw ConflictException.staleBookingVersion();
        if(cancelBooking.getStatus().equals(BookingStatus.COMPLETED)) throw  UnprocessableEntityException.bookingRuleViolation("Can't cancel completed booking");
        if(!OffsetDateTime.now(officeZone).isBefore(DateTimeConverter.toOffsetDateTime(cancelBooking.getStartAt(), officeZone))) throw ConflictException.bookingAlreadyStarted();

        cancelBooking.setStatus(BookingStatus.CANCELLED);

        return bookingRepository.save(cancelBooking);
    }
}