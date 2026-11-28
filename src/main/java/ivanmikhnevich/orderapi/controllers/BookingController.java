package ivanmikhnevich.orderapi.controllers;

import ivanmikhnevich.orderapi.dao.Booking;
import ivanmikhnevich.orderapi.services.BookingService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;

import java.util.List;

@RequiredArgsConstructor
public class BookingController {

    private final BookingService bookingService;

    @PostMapping("/bookings")
    @GetMapping("/bookings/me")
    @GetMapping("/bookings/{id}")
    @PatchMapping("/bookings/{id}")
    @PostMapping("/bookings/{id}/cancel")

    //Admin
    @GetMapping("/admin/bookings")
    public List<Booking> getBookings(){
        return bookingService.getAllBookings();
    }
}
