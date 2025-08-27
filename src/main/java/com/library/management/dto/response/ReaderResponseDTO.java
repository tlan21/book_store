package com.library.management.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

/**
 * DTO for Reader response data
 * 
 * @author Library Management Team
 * @version 1.0.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ReaderResponseDTO {

    private Integer id;
    private String name;
    private String email;
    private String phone;
    private String address;
    private LocalDate dateOfBirth;
    private LocalDate registrationDate;
    private Integer totalFines;
    private Integer activeBorrowedBooks;
    private Integer totalBorrowSessions;
    private Boolean hasOverdueBooks;
    private List<ActiveBorrowDTO> activeborrows;
    private List<RoomBookingSummaryDTO> roomBookings;

    /**
     * Constructor for basic reader info
     */
    public ReaderResponseDTO(Integer id, String name, String email, String phone, String address,
                           LocalDate dateOfBirth, LocalDate registrationDate, Integer totalFines) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.address = address;
        this.dateOfBirth = dateOfBirth;
        this.registrationDate = registrationDate;
        this.totalFines = totalFines;
    }

    /**
     * Inner DTO for active borrows
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ActiveBorrowDTO {
        private Integer sessionId;
        private LocalDate borrowDate;
        private LocalDate dueDate;
        private Integer totalBooks;
        private Boolean isOverdue;
        private Long daysOverdue;
        private List<String> bookTitles;
    }

    /**
     * Inner DTO for room booking summary
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RoomBookingSummaryDTO {
        private Integer bookingId;
        private String roomName;
        private LocalDate bookingDate;
        private String startTime;
        private String endTime;
        private String status;
    }
}