package com.library.management.controller;

import com.library.management.dto.request.RoomBookingRequestDTO;
import com.library.management.dto.response.ApiResponseDTO;
import com.library.management.dto.response.RoomBookingResponseDTO;
import com.library.management.service.RoomBookingService;
import com.library.management.sql.QueryCollector;
import com.library.management.sql.QueryJsonBuilder;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

/**
 * REST Controller for Room Booking operations
 * 
 * @author Library Management Team
 * @version 1.0.0
 */
@RestController
@RequestMapping("/room-bookings")
@RequiredArgsConstructor
@Tag(name = "Room Booking", description = "APIs for managing reading room bookings")
public class RoomBookingController {

    private final RoomBookingService roomBookingService;

    @Operation(
        summary = "Book a reading room",
        description = "Create a new room booking. Validates room availability for the requested time slot."
    )
    @PostMapping
    public ResponseEntity<ApiResponseDTO<RoomBookingResponseDTO>> bookRoom(
            @Valid @RequestBody RoomBookingRequestDTO requestDTO) {
        RoomBookingResponseDTO booking = roomBookingService.createRoomBooking(requestDTO);

        String raw = QueryCollector.drainAsString();
        String pretty = QueryJsonBuilder.build(raw);

        return ResponseEntity.status(HttpStatus.CREATED)
            .body(ApiResponseDTO.success(booking, "Room booked successfully").withQuery(pretty));
    }

    @Operation(
        summary = "Get room booking by ID",
        description = "Retrieve detailed information about a specific room booking"
    )
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponseDTO<RoomBookingResponseDTO>> getBookingById(
            @Parameter(description = "Booking ID", required = true) @PathVariable Integer id) {
        RoomBookingResponseDTO booking = roomBookingService.getRoomBookingById(id);

        String raw = QueryCollector.drainAsString();
        String pretty = QueryJsonBuilder.build(raw);

        return ResponseEntity.ok(ApiResponseDTO.success(booking, "Room booking retrieved successfully").withQuery(pretty));
    }

    @Operation(
        summary = "Get bookings by reader",
        description = "Retrieve all room bookings for a specific reader"
    )
    @GetMapping("/reader/{readerId}")
    public ResponseEntity<ApiResponseDTO<List<RoomBookingResponseDTO>>> getBookingsByReader(
            @Parameter(description = "Reader ID", required = true) @PathVariable Integer readerId) {
        List<RoomBookingResponseDTO> bookings = roomBookingService.getRoomBookingsByReader(readerId);

        String raw = QueryCollector.drainAsString();
        String pretty = QueryJsonBuilder.build(raw);

        return ResponseEntity.ok(ApiResponseDTO.success(bookings, "Reader bookings retrieved successfully").withQuery(pretty));
    }

    @Operation(
        summary = "Get bookings for specific date",
        description = "Retrieve all room bookings for a specific date"
    )
    @GetMapping("/date/{date}")
    public ResponseEntity<ApiResponseDTO<List<RoomBookingResponseDTO>>> getBookingsByDate(
            @Parameter(description = "Booking date (YYYY-MM-DD)", required = true)
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        List<RoomBookingResponseDTO> bookings = roomBookingService.getRoomBookingsByDate(date);

        String raw = QueryCollector.drainAsString();
        String pretty = QueryJsonBuilder.build(raw);

        return ResponseEntity.ok(ApiResponseDTO.success(bookings, "Date bookings retrieved successfully").withQuery(pretty));
    }

    @Operation(
        summary = "Check room availability",
        description = "Check if a room is available for a specific time slot"
    )
    @GetMapping("/rooms/{roomId}/availability")
    public ResponseEntity<ApiResponseDTO<Boolean>> checkRoomAvailability(
            @Parameter(description = "Room ID", required = true) @PathVariable Integer roomId,
            @Parameter(description = "Date (YYYY-MM-DD)", required = true)
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @Parameter(description = "Start time (HH:MM)", required = true)
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.TIME) LocalTime startTime,
            @Parameter(description = "End time (HH:MM)", required = true)
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.TIME) LocalTime endTime) {
        boolean isAvailable = roomBookingService.isRoomAvailable(roomId, date, startTime, endTime);

        String raw = QueryCollector.drainAsString();
        String pretty = QueryJsonBuilder.build(raw);

        return ResponseEntity.ok(ApiResponseDTO.success(isAvailable, "Room availability checked").withQuery(pretty));
    }

    @Operation(
        summary = "Cancel room booking",
        description = "Cancel an existing room booking"
    )
    @PatchMapping("/{id}/cancel")
    public ResponseEntity<ApiResponseDTO<RoomBookingResponseDTO>> cancelBooking(
            @Parameter(description = "Booking ID", required = true) @PathVariable Integer id) {
        RoomBookingResponseDTO booking = roomBookingService.cancelRoomBooking(id);

        String raw = QueryCollector.drainAsString();
        String pretty = QueryJsonBuilder.build(raw);

        return ResponseEntity.ok(ApiResponseDTO.success(booking, "Room booking cancelled successfully").withQuery(pretty));
    }

    @Operation(
        summary = "Get available rooms",
        description = "Get all available rooms for a specific time slot"
    )
    @GetMapping("/available-rooms")
    public ResponseEntity<ApiResponseDTO<List<Object>>> getAvailableRooms(
            @Parameter(description = "Date (YYYY-MM-DD)", required = true)
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @Parameter(description = "Start time (HH:MM)", required = true)
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.TIME) LocalTime startTime,
            @Parameter(description = "End time (HH:MM)", required = true)
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.TIME) LocalTime endTime) {
        List<Object> availableRooms = roomBookingService.getAvailableRooms(date, startTime, endTime);

        String raw = QueryCollector.drainAsString();
        String pretty = QueryJsonBuilder.build(raw);

        return ResponseEntity.ok(ApiResponseDTO.success(availableRooms, "Available rooms retrieved successfully").withQuery(pretty));
    }

    @Operation(
        summary = "Get all room bookings",
        description = "Retrieve all room bookings in the system"
    )
    @GetMapping
    public ResponseEntity<ApiResponseDTO<List<RoomBookingResponseDTO>>> getAllBookings() {
        List<RoomBookingResponseDTO> bookings = roomBookingService.getAllRoomBookings();

        String raw = QueryCollector.drainAsString();
        String pretty = QueryJsonBuilder.build(raw);

        return ResponseEntity.ok(ApiResponseDTO.success(bookings, "All room bookings retrieved successfully").withQuery(pretty));
    }

    @Operation(
        summary = "Get active room bookings",
        description = "Retrieve all currently active room bookings"
    )
    @GetMapping("/active")
    public ResponseEntity<ApiResponseDTO<List<RoomBookingResponseDTO>>> getActiveBookings() {
        List<RoomBookingResponseDTO> bookings = roomBookingService.getActiveRoomBookings();

        String raw = QueryCollector.drainAsString();
        String pretty = QueryJsonBuilder.build(raw);

        return ResponseEntity.ok(ApiResponseDTO.success(bookings, "Active room bookings retrieved successfully").withQuery(pretty));
    }
}