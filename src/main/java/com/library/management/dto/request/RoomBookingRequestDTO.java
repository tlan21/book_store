package com.library.management.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * DTO for Room Booking creation and update requests
 * 
 * @author Library Management Team
 * @version 1.0.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RoomBookingRequestDTO {

    @NotNull(message = "Reading room ID is required")
    @Positive(message = "Reading room ID must be positive")
    private Integer readingRoomId;

    @NotNull(message = "Reader ID is required")
    @Positive(message = "Reader ID must be positive")
    private Integer readerId;

    @NotNull(message = "Librarian ID is required")
    @Positive(message = "Librarian ID must be positive")
    private Integer librarianId;

    @NotNull(message = "Booking date is required")
    private LocalDate bookingDate;

    @NotNull(message = "Start time is required")
    private LocalTime startTime;

    @NotNull(message = "End time is required")
    private LocalTime endTime;
}