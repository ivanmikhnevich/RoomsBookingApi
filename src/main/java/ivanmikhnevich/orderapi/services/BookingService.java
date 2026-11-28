package ivanmikhnevich.orderapi.services;

import ivanmikhnevich.orderapi.dao.Booking;
import ivanmikhnevich.orderapi.dao.Room;
import ivanmikhnevich.orderapi.dto.BookingRequest;
import ivanmikhnevich.orderapi.enums.BookingStatus;
import ivanmikhnevich.orderapi.exceptions.sub_exceptions.ConflictException;
import ivanmikhnevich.orderapi.exceptions.sub_exceptions.NotFoundException;
import ivanmikhnevich.orderapi.repository.BookingRepository;
import ivanmikhnevich.orderapi.repository.RoomRepository;
import org.springframework.dao.DataIntegrityViolationException;

import java.util.List;

public class BookingService {
 /*   private BookingRepository bookingRepository;
    private RoomRepository roomRepository;

    public Booking createBooking(BookingRequest req) {
        List<Room> candidates = (req.equipmentCodes() == null || req.equipmentCodes().isEmpty())
                ? roomRepository.findAvailableRooms(req.startAt(), req.endAt(), req.attendees())
                : roomRepository.findAvailableRoomsWithEquipment(
                req.startAt(), req.endAt(), req.attendees(),
                req.equipmentCodes(), req.equipmentCodes().size());

        if (candidates.isEmpty()) {
            throw NotFoundException.roomNotFound();
        }

        Room room = candidates.get(0);

        Booking booking = new Booking();
        booking.setRoom(room);
        booking.setOwnerSubject(req.ownerSubject());
        booking.setStartAt(req.startAt());
        booking.setEndAt(req.endAt());
        booking.setAttendees(req.attendees());
        booking.setPurpose(req.purpose());
        booking.setStatus(BookingStatus.CONFIRMED);

        try {
            return bookingRepository.saveAndFlush(booking);
        } catch (DataIntegrityViolationException e) {
            throw ConflictException.roomUnavailable();
        }
    }

    public List<Booking> getAllBookings(){
        return bookingRepository.findAll();
    }*/

}
