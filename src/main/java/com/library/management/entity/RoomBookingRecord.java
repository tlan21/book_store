package com.library.management.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.EqualsAndHashCode;

/**
 * RoomBookingRecord entity representing the relationship between reading rooms and bookings
 * 
 * @author Library Management Team
 * @version 1.0.0
 */
@Entity
@Table(name = "room_booking_record")
@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class RoomBookingRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    private Integer id;

    @NotNull(message = "Reading room ID is required")
    @Column(name = "reading_roomid", nullable = false)
    private Integer readingRoomId;

    @NotNull(message = "Room booking ID is required")
    @Column(name = "room_bookingid", nullable = false)
    private Integer roomBookingId;

    @NotNull(message = "Bill detail ID is required")
    @Column(name = "bill_detailid", nullable = false)
    private Integer billDetailId;

    // Many-to-one relationship with ReadingRoom
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reading_roomid", referencedColumnName = "id", insertable = false, updatable = false)
    private ReadingRoom readingRoom;

    // Many-to-one relationship with RoomBooking
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "room_bookingid", referencedColumnName = "id", insertable = false, updatable = false)
    private RoomBooking roomBooking;

    // Many-to-one relationship with BillDetail
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bill_detailid", referencedColumnName = "id", insertable = false, updatable = false)
    private BillDetail billDetail;

    /**
     * Constructor without relationships to avoid circular references
     */
    public RoomBookingRecord(Integer readingRoomId, Integer roomBookingId, Integer billDetailId) {
        this.readingRoomId = readingRoomId;
        this.roomBookingId = roomBookingId;
        this.billDetailId = billDetailId;
    }
}