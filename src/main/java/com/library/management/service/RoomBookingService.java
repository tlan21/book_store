package com.library.management.service;

import com.library.management.dto.request.RoomBookingRequestDTO;
import com.library.management.dto.response.RoomBookingResponseDTO;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

/**
 * Service interface for Room Booking operations
 * 
 * @author Library Management Team
 * @version 1.0.0
 */
public interface RoomBookingService {

    /**
     * Create a new room booking
     * 
     * @param requestDTO Room booking request data
     * @return Created room booking response
     */
    RoomBookingResponseDTO createRoomBooking(RoomBookingRequestDTO requestDTO);

    /**
     * Get room booking by ID
     * 
     * @param id Room booking ID
     * @return Room booking response
     */
    RoomBookingResponseDTO getRoomBookingById(Integer id);

    /**
     * Get all room bookings for a specific reader
     * 
     * @param readerId Reader ID
     * @return List of room booking responses
     */
    List<RoomBookingResponseDTO> getRoomBookingsByReader(Integer readerId);

    /**
     * Get all room bookings for a specific date
     * 
     * @param date Booking date
     * @return List of room booking responses
     */
    List<RoomBookingResponseDTO> getRoomBookingsByDate(LocalDate date);

    /**
     * Check if a room is available for a specific time slot
     * 
     * @param roomId Room ID
     * @param date Booking date
     * @param startTime Start time
     * @param endTime End time
     * @return true if room is available, false otherwise
     */
    boolean isRoomAvailable(Integer roomId, LocalDate date, LocalTime startTime, LocalTime endTime);

    /**
     * Cancel a room booking
     * 
     * @param id Room booking ID
     * @return Cancelled room booking response
     */
    RoomBookingResponseDTO cancelRoomBooking(Integer id);

    /**
     * Get all available rooms for a specific time slot
     * 
     * @param date Booking date
     * @param startTime Start time
     * @param endTime End time
     * @return List of available rooms
     */
    List<Object> getAvailableRooms(LocalDate date, LocalTime startTime, LocalTime endTime);

    /**
     * Get all room bookings
     * 
     * @return List of all room booking responses
     */
    List<RoomBookingResponseDTO> getAllRoomBookings();

    /**
     * Get active room bookings
     * 
     * @return List of active room booking responses
     */
    List<RoomBookingResponseDTO> getActiveRoomBookings();

    /**
     * Calculate booking fee based on room hourly rate and duration
     * 
     * @param roomId Room ID
     * @param startTime Start time
     * @param endTime End time
     * @return Calculated fee
     */
    java.math.BigDecimal calculateBookingFee(Integer roomId, LocalTime startTime, LocalTime endTime);
}