package ivanmikhnevich.orderapi.controllers;

import ivanmikhnevich.orderapi.dao.Booking;
import ivanmikhnevich.orderapi.dao.RoomDateOverrideId;
import ivanmikhnevich.orderapi.dto.BookingRequest;
import ivanmikhnevich.orderapi.dto.BookingResponse;
import ivanmikhnevich.orderapi.services.BookingService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
public class BookingController {

    private final BookingService bookingService;

    @PostMapping("/bookings")
    public ResponseEntity<BookingResponse> makeBooking(@RequestBody BookingRequest request){
        Booking created = bookingService.createBooking(request, "I'm owner");
        URI location = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}").buildAndExpand(created.getId()).toUri();
        return ResponseEntity.created(location).body(BookingResponse.from(created));
    }

    @GetMapping("/bookings/me")
    public ResponseEntity<List<Booking>> getMyBookings(@RequestBody String owner){
        List<Booking> ownerBookings = bookingService.getAllOwnerBookings(owner);
        return ResponseEntity.ok(ownerBookings);
    }

    @GetMapping("/bookings/{id}")
    public ResponseEntity<Booking> getBooking(@RequestBody UUID bookingId){
        Booking booking = bookingService.getBookingById(bookingId);
        return ResponseEntity.ok(booking);
    }

    @PatchMapping("/bookings/{id}")
    public ResponseEntity<Booking> postponeBooking(@RequestBody UUID bookingId, @RequestBody RoomDateOverrideId roomId, @RequestBody OffsetDateTime startAt, @RequestBody OffsetDateTime endAt, @RequestBody Integer expectedVersion){
        Booking changedBooking = bookingService.postponeBooking(bookingId, roomId, startAt, endAt, expectedVersion);
        return ResponseEntity.ok(changedBooking);
    }

    @PostMapping("/bookings/{id}/cancel")
    public ResponseEntity<Booking> calloffBooking(@RequestBody UUID bookingId, @RequestBody Integer expectedVersion){
        Booking cancelledBooking = bookingService.cancelBooking(bookingId, expectedVersion);
        return ResponseEntity.ok(cancelledBooking);
    }

    //Admin
    @GetMapping("/admin/bookings")
    public List<Booking> getBookings(){
        return bookingService.getAllBookings();
    }
}
