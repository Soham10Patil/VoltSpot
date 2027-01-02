package com.voltspot.booking.service;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class BookingScheduler {

    private final BookingService bookingService;

    public BookingScheduler(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    // Runs automatically every 1 minute
    @Scheduled(fixedRate = 60000)
    public void checkNoShowBookings() {

        bookingService.markNoShowBookings();

        System.out.println("No-show booking check completed!");
    }
}
