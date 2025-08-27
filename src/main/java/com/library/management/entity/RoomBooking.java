package com.library.management.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

/**
 * RoomBooking entity representing room bookings in the library system
 * 
 * @author Library Management Team
 * @version 1.0.0
 */
@Entity
@Table(name = "room_booking")
@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class RoomBooking {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    private Integer id;

    @NotNull(message = "Librarian ID is required")
    @Column(name = "librarianid", nullable = false)
    private Integer librarianId;

    @NotNull(message = "Reader ID is required")
    @Column(name = "readerid", nullable = false)
    private Integer readerId;

    @NotNull(message = "Booking date is required")
    @Column(name = "booking_date", nullable = false)
    private LocalDate bookingDate;

    @NotNull(message = "Start time is required")
    @Column(name = "start_time", nullable = false)
    private LocalTime startTime;

    @NotNull(message = "End time is required")
    @Column(name = "end_time", nullable = false)
    private LocalTime endTime;

    @NotNull(message = "Total fee is required")
    @Column(name = "total_fee", nullable = false, precision = 10, scale = 2)
    private BigDecimal totalFee;

    @Size(max = 255, message = "Status must not exceed 255 characters")
    @Column(name = "status", length = 255)
    private String status;

    // Many-to-one relationship with Reader
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "readerid", referencedColumnName = "id", insertable = false, updatable = false)
    private Reader reader;

    // Many-to-one relationship with ReadingRoom
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reading_roomid", referencedColumnName = "id")
    private ReadingRoom readingRoom;

    /**
     * Constructor without relationships to avoid circular references
     */
    public RoomBooking(Integer librarianId, Integer readerId, LocalDate bookingDate, 
                      LocalTime startTime, LocalTime endTime, BigDecimal totalFee, String status) {
        this.librarianId = librarianId;
        this.readerId = readerId;
        this.bookingDate = bookingDate;
        this.startTime = startTime;
        this.endTime = endTime;
        this.totalFee = totalFee;
        this.status = status != null ? status : BookingStatus.CONFIRMED.name();
    }

    /**
     * Enum for booking status
     */
    public enum BookingStatus {
        PENDING,
        CONFIRMED,
        CANCELLED,
        COMPLETED
    }

    /**
     * Check if booking is active (confirmed and within time range)
     */
    public boolean isActive() {
        return BookingStatus.CONFIRMED.name().equals(this.status) && 
               LocalDate.now().equals(this.bookingDate) &&
               LocalTime.now().isAfter(this.startTime) && 
               LocalTime.now().isBefore(this.endTime);
    }
}