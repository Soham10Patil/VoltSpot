package com.voltspot.booking.service;

import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Service;

import com.voltspot.booking.dto.BookingRequest;
import com.voltspot.booking.dto.ConnectorResponse;
import com.voltspot.booking.dto.StationResponse;
import com.voltspot.booking.entity.ArrivalStatus;
import com.voltspot.booking.entity.Booking;
import com.voltspot.booking.entity.BookingStatus;
import com.voltspot.booking.repository.BookingRepository;

@Service
public class BookingService {

    private final BookingRepository bookingRepository;
    private final StationClientService stationClientService;

    public BookingService(
            BookingRepository bookingRepository,
            StationClientService stationClientService) {

        this.bookingRepository = bookingRepository;
        this.stationClientService = stationClientService;
    }

    // 1. Validate Station and Connector
    private void validateStationAndConnector(
            Long stationId, Long connectorId) {

        // Check Station
        StationResponse station =
                stationClientService.getStation(stationId);

        if (station == null) {
            throw new RuntimeException("Station not found!");
        }

        // Check Station Approval
        if (station.getApprovalStatus() == null ||
                !station.getApprovalStatus().equalsIgnoreCase("APPROVED")) {

            throw new RuntimeException(
                    "Station is not approved!");
        }

        // Check Connector
        ConnectorResponse connector =
                stationClientService.getConnector(connectorId);

        if (connector == null) {
            throw new RuntimeException("Connector not found!");
        }

        // Check Connector belongs to requested Station
        if (connector.getStation() == null ||
                connector.getStation().getId() == null ||
                !connector.getStation().getId().equals(stationId)) {

            throw new RuntimeException(
                    "Connector does not belong to this station!");
        }

        // Check Connector Status
        if (connector.getStatus() == null ||
                !connector.getStatus().equalsIgnoreCase("AVAILABLE")) {

            throw new RuntimeException(
                    "Connector is not available!");
        }
    }

    // 2. Check Availability
    public boolean checkAvailability(
            Long connectorId,
            LocalDateTime startTime,
            LocalDateTime endTime) {

        if (connectorId == null ||
                startTime == null ||
                endTime == null) {

            throw new RuntimeException(
                    "Connector ID and booking times are required!");
        }

        if (!startTime.isBefore(endTime)) {
            throw new RuntimeException(
                    "End time must be after start time!");
        }

        List<Booking> conflicts =
                bookingRepository
                .findByConnectorIdAndBookingStatusAndStartTimeLessThanAndEndTimeGreaterThan(
                        connectorId,
                        BookingStatus.CONFIRMED,
                        endTime,
                        startTime
                );

        return conflicts.isEmpty();
    }

    // 3. Create Booking
    public Booking createBooking(BookingRequest request) {

        if (request == null) {
            throw new RuntimeException(
                    "Booking request is required!");
        }

        if (request.getStartTime() == null ||
                request.getEndTime() == null) {

            throw new RuntimeException(
                    "Booking start time and end time are required!");
        }

        if (!request.getStartTime().isAfter(LocalDateTime.now())) {
            throw new RuntimeException(
                    "Booking time must be in the future!");
        }

        if (!request.getEndTime().isAfter(request.getStartTime())) {
            throw new RuntimeException(
                    "End time must be after start time!");
        }

        // Validate Station and Connector using Station Service
        validateStationAndConnector(
                request.getStationId(),
                request.getConnectorId()
        );

        // Check Slot Availability
        boolean available = checkAvailability(
                request.getConnectorId(),
                request.getStartTime(),
                request.getEndTime()
        );

        if (!available) {
            throw new RuntimeException(
                    "Connector is already booked for this time!");
        }

        Booking booking = new Booking();

        booking.setUserId(request.getUserId());
        booking.setStationId(request.getStationId());
        booking.setConnectorId(request.getConnectorId());
        booking.setStartTime(request.getStartTime());
        booking.setEndTime(request.getEndTime());

        booking.setBookingStatus(BookingStatus.CONFIRMED);
        booking.setArrivalStatus(ArrivalStatus.NOT_ARRIVED);

        return bookingRepository.save(booking);
    }

    // 4. Get All Bookings
    public List<Booking> getAllBookings() {

        return bookingRepository.findAll();
    }

    // 5. Get Booking By ID
    public Booking getBookingById(Long id) {

        return bookingRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Booking not found!"));
    }

    // 6. Cancel Booking
    public Booking cancelBooking(Long id) {

        Booking booking = getBookingById(id);

        if (booking.getBookingStatus() != BookingStatus.CONFIRMED) {
            throw new RuntimeException(
                    "Only confirmed bookings can be cancelled!");
        }

        booking.setBookingStatus(BookingStatus.CANCELLED);

        return bookingRepository.save(booking);
    }

    // 7. Booking History
    public List<Booking> getBookingHistory(Long userId) {

        return bookingRepository.findByUserId(userId);
    }

    // 8. Verify Arrival
    public Booking verifyArrival(Long id) {

        Booking booking = getBookingById(id);

        if (booking.getBookingStatus() != BookingStatus.CONFIRMED) {
            throw new RuntimeException(
                    "Only confirmed bookings can verify arrival!");
        }

        if (booking.getArrivalStatus() != ArrivalStatus.NOT_ARRIVED) {
            throw new RuntimeException(
                    "Arrival already verified or booking marked no-show!");
        }

        LocalDateTime now = LocalDateTime.now();

        LocalDateTime startTime = booking.getStartTime();

        LocalDateTime graceEndTime = startTime.plusMinutes(15);

        if (now.isBefore(startTime) || now.isAfter(graceEndTime)) {
            throw new RuntimeException(
                    "Arrival verification is allowed only during booking time and 15 minutes grace period!");
        }

        booking.setArrivalStatus(ArrivalStatus.ARRIVED);
        booking.setArrivalVerifiedAt(now);

        return bookingRepository.save(booking);
    }

    // 9. Mark No-Show Bookings
    public void markNoShowBookings() {

        LocalDateTime now = LocalDateTime.now();

        List<Booking> bookings =
                bookingRepository.findByBookingStatus(
                        BookingStatus.CONFIRMED
                );

        for (Booking booking : bookings) {

            LocalDateTime graceEndTime =
                    booking.getStartTime().plusMinutes(15);

            if (booking.getArrivalStatus() == ArrivalStatus.NOT_ARRIVED
                    && now.isAfter(graceEndTime)) {

                booking.setBookingStatus(BookingStatus.NO_SHOW);
                booking.setArrivalStatus(ArrivalStatus.NO_SHOW);

                bookingRepository.save(booking);
            }
        }
    }
}
