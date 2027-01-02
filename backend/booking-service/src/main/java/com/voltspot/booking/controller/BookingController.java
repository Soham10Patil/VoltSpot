package com.voltspot.booking.controller;

import java.time.LocalDateTime;
import java.util.List;

import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.*;

import com.voltspot.booking.dto.BookingRequest;
import com.voltspot.booking.entity.Booking;
import com.voltspot.booking.service.BookingService;

@RestController
@RequestMapping("/api/bookings")
@CrossOrigin(origins = "http://localhost:5173")
public class BookingController {

    private final BookingService bookingService;

    public BookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    @PostMapping
    public Booking createBooking(@Valid @RequestBody BookingRequest request) {
        return bookingService.createBooking(request);
    }

    @GetMapping
    public List<Booking> getAllBookings() {
        return bookingService.getAllBookings();
    }

    @GetMapping("/{id}")
    public Booking getBookingById(@PathVariable Long id) {
        return bookingService.getBookingById(id);
    }

    @GetMapping("/availability")
    public String checkAvailability(
            @RequestParam Long connectorId,
            @RequestParam String startTime,
            @RequestParam String endTime) {

        boolean available = bookingService.checkAvailability(
                connectorId,
                LocalDateTime.parse(startTime),
                LocalDateTime.parse(endTime));

        return available
                ? "Connector is available!"
                : "Connector is already booked!";
    }

    @PutMapping("/{id}/cancel")
    public Booking cancelBooking(@PathVariable Long id) {
        return bookingService.cancelBooking(id);
    }

    @PutMapping("/{id}/arrival")
    public Booking verifyArrival(@PathVariable Long id) {
        return bookingService.verifyArrival(id);
    }

    @GetMapping("/history/{userId}")
    public List<Booking> getBookingHistory(@PathVariable Long userId) {
        return bookingService.getBookingHistory(userId);
    }
}
