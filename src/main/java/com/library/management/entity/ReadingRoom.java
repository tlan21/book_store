package com.library.management.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.util.Set;

/**
 * ReadingRoom entity representing reading rooms available for booking
 * 
 * @author Library Management Team
 * @version 1.0.0
 */
@Entity
@Table(name = "reading_room")
@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class ReadingRoom {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    private Integer id;

    @NotBlank(message = "Room name is required")
    @Size(max = 255, message = "Name must not exceed 255 characters")
    @Column(name = "name", nullable = false, length = 255)
    private String name;

    @Size(max = 255, message = "Location must not exceed 255 characters")
    @Column(name = "location", length = 255)
    private String location;

    @NotNull(message = "Capacity is required")
    @Column(name = "capacity", nullable = false)
    private Integer capacity;

    @NotNull(message = "Hourly rate is required")
    @Column(name = "hourly_rate", nullable = false, precision = 10, scale = 2)
    private BigDecimal hourlyRate;

    @Size(max = 255, message = "Status must not exceed 255 characters")
    @Column(name = "status", length = 255)
    private String status;

    // One-to-many relationship with RoomBooking
    @OneToMany(mappedBy = "readingRoom", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    private Set<RoomBooking> roomBookings;

    /**
     * Constructor without collections to avoid circular references
     */
    public ReadingRoom(String name, String location, Integer capacity, BigDecimal hourlyRate, String status) {
        this.name = name;
        this.location = location;
        this.capacity = capacity;
        this.hourlyRate = hourlyRate;
        this.status = status != null ? status : RoomStatus.AVAILABLE.name();
    }

    /**
     * Enum for room status
     */
    public enum RoomStatus {
        AVAILABLE,
        OCCUPIED,
        MAINTENANCE,
        OUT_OF_SERVICE
    }

    /**
     * Check if room is available
     */
    public boolean isAvailable() {
        return RoomStatus.AVAILABLE.name().equals(this.status);
    }
}