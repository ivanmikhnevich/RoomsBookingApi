package ivanmikhnevich.orderapi.controllers;

import ivanmikhnevich.orderapi.dao.Booking;
import ivanmikhnevich.orderapi.dao.RoomDateOverrideId;
import ivanmikhnevich.orderapi.dto.BookingRequest;
import ivanmikhnevich.orderapi.dto.BookingResponse;
import ivanmikhnevich.orderapi.services.BookingService;
import ivanmikhnevich.orderapi.utils.CurrentUserProvider;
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
    private final CurrentUserProvider currentUserProvider;

    @PostMapping("/bookings")
    public ResponseEntity<BookingResponse> makeBooking(@RequestBody BookingRequest request) {
        Booking created = bookingService.createBooking(request, currentUserProvider.getSubject());
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}").buildAndExpand(created.getId()).toUri();
        return ResponseEntity.created(location).body(BookingResponse.from(created));
    }

    //Admin can use this one to look at the bookings of a defined one person
    @GetMapping("/bookings/me")
    public ResponseEntity<List<Booking>> getOwnerBookings(@RequestParam String owner) {
        List<Booking> ownerBookings = bookingService.getAllOwnerBookings(currentUserProvider.getSubject(), owner, currentUserProvider.isAdmin());
        return ResponseEntity.ok(ownerBookings);
    }

    @GetMapping("/bookings/{id}")
    public ResponseEntity<Booking> getBooking(@PathVariable UUID id) {
        Booking booking = bookingService.getBookingForUser(id, currentUserProvider.getSubject(), currentUserProvider.isAdmin());
        return ResponseEntity.ok(booking);
    }

    @PatchMapping("/bookings/{id}")
    public ResponseEntity<Booking> postponeBooking(@PathVariable UUID id, @RequestParam UUID roomId, @RequestParam OffsetDateTime startAt, @RequestParam OffsetDateTime endAt, @RequestParam Integer expectedVersion){
        Booking changedBooking = bookingService.postponeBooking(id, roomId, startAt, endAt, expectedVersion, currentUserProvider.getSubject(), currentUserProvider.isAdmin());
        return ResponseEntity.ok(changedBooking);
    }

    @PostMapping("/bookings/{id}/cancel")
    public ResponseEntity<Booking> calloffBooking(@PathVariable UUID id, @RequestParam Integer expectedVersion){
        Booking cancelledBooking = bookingService.cancelBooking(id, expectedVersion, currentUserProvider.getSubject(), currentUserProvider.isAdmin());
        return ResponseEntity.ok(cancelledBooking);
    }

    //Admin
    @GetMapping("/admin/bookings")
    public List<Booking> getBookings(){
        return bookingService.getAllBookings();
    }
}
