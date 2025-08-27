package com.library.management.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

/**
 * DTO for Room Booking response data
 * 
 * @author Library Management Team
 * @version 1.0.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RoomBookingResponseDTO {

    private Integer id;
    private Integer readingRoomId;
    private String roomName;
    private String roomLocation;
    private Integer roomCapacity;
    private Integer readerId;
    private String readerName;
    private String readerEmail;
    private Integer librarianId;
    private String librarianName;
    private LocalDate bookingDate;
    private LocalTime startTime;
    private LocalTime endTime;
    private BigDecimal totalFee;
    private String status;
    private Integer durationHours;
    private Boolean isActive;

    /**
     * Constructor for basic booking info
     */
    public RoomBookingResponseDTO(Integer id, Integer readingRoomId, Integer readerId, Integer librarianId,
                                 LocalDate bookingDate, LocalTime startTime, LocalTime endTime,
                                 BigDecimal totalFee, String status) {
        this.id = id;
        this.readingRoomId = readingRoomId;
        this.readerId = readerId;
        this.librarianId = librarianId;
        this.bookingDate = bookingDate;
        this.startTime = startTime;
        this.endTime = endTime;
        this.totalFee = totalFee;
        this.status = status;
        this.durationHours = calculateDurationHours();
        this.isActive = "CONFIRMED".equals(status) && 
                       LocalDate.now().equals(bookingDate) &&
                       LocalTime.now().isAfter(startTime) && 
                       LocalTime.now().isBefore(endTime);
    }

    private Integer calculateDurationHours() {
        if (startTime != null && endTime != null) {
            return (int) java.time.Duration.between(startTime, endTime).toHours();
        }
        return 0;
    }
}