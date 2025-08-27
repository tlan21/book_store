package com.library.management.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

/**
 * DTO for Borrow Session response data
 * 
 * @author Library Management Team
 * @version 1.0.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class BorrowSessionResponseDTO {

    private Integer id;
    private Integer readerId;
    private String readerName;
    private String readerEmail;
    private Integer librarianId;
    private String librarianName;
    private LocalDate borrowDate;
    private LocalDate dueDate;
    private LocalDate returnDate;
    private Integer totalBooks;
    private Integer totalFine;
    private Boolean isOverdue;
    private Long daysOverdue;
    private String status; // "ACTIVE", "COMPLETED", "OVERDUE"
    private List<BookBorrowDetailDTO> borrowedBooks;

    /**
     * Constructor for basic session info
     */
    public BorrowSessionResponseDTO(Integer id, Integer readerId, Integer librarianId, 
                                   LocalDate borrowDate, LocalDate dueDate, LocalDate returnDate,
                                   Integer totalBooks, Integer totalFine) {
        this.id = id;
        this.readerId = readerId;
        this.librarianId = librarianId;
        this.borrowDate = borrowDate;
        this.dueDate = dueDate;
        this.returnDate = returnDate;
        this.totalBooks = totalBooks;
        this.totalFine = totalFine;
        this.isOverdue = returnDate == null && dueDate != null && LocalDate.now().isAfter(dueDate);
        this.daysOverdue = this.isOverdue ? 
            java.time.temporal.ChronoUnit.DAYS.between(dueDate, LocalDate.now()) : 0;
        this.status = determineStatus();
    }

    private String determineStatus() {
        if (returnDate != null) {
            return "COMPLETED";
        } else if (isOverdue) {
            return "OVERDUE";
        } else {
            return "ACTIVE";
        }
    }

    /**
     * Inner DTO for borrowed book details
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class BookBorrowDetailDTO {
        private Integer bookId;
        private String bookTitle;
        private String authorName;
        private String categoryName;
        private LocalDate dueDate;
        private Integer fineAmount;
        private Boolean isOverdue;
        private Long daysOverdue;
    }
}