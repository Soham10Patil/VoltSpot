package com.voltspot.booking.repository;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.voltspot.booking.entity.Booking;
import com.voltspot.booking.entity.BookingStatus;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {

    // Get bookings by user
    List<Booking> findByUserId(Long userId);

    // Get bookings by connector
    List<Booking> findByConnectorId(Long connectorId);

    // Get bookings by status
    List<Booking> findByBookingStatus(BookingStatus status);

    // Check overlapping bookings
    List<Booking> findByConnectorIdAndBookingStatusAndStartTimeLessThanAndEndTimeGreaterThan(
            Long connectorId,
            BookingStatus status,
            LocalDateTime endTime,
            LocalDateTime startTime
    );
}
