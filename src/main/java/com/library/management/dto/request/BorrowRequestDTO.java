package com.library.management.dto.request;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

/**
 * DTO for Borrow Session creation requests
 * 
 * @author Library Management Team
 * @version 1.0.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class BorrowRequestDTO {

    @NotNull(message = "Reader ID is required")
    @Positive(message = "Reader ID must be positive")
    private Integer readerId;

    @NotNull(message = "Librarian ID is required")
    @Positive(message = "Librarian ID must be positive")
    private Integer librarianId;

    @NotNull(message = "Borrow date is required")
    private LocalDate borrowDate;

    @NotEmpty(message = "At least one book must be selected")
    @Size(max = 10, message = "Maximum 10 books can be borrowed per session")
    private List<Integer> bookIds;

    /**
     * Inner class for individual book borrow details
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class BookBorrowInfo {
        @NotNull(message = "Book ID is required")
        @Positive(message = "Book ID must be positive")
        private Integer bookId;
        
        @NotNull(message = "Due date is required")
        private LocalDate dueDate;
    }
}