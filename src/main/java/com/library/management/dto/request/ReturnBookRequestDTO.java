package com.library.management.dto.request;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

/**
 * DTO for Book Return requests
 * 
 * @author Library Management Team
 * @version 1.0.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ReturnBookRequestDTO {

    @NotNull(message = "Borrow session ID is required")
    @Positive(message = "Borrow session ID must be positive")
    private Integer borrowSessionId;

    @NotNull(message = "Return date is required")
    private LocalDate returnDate;

    @NotEmpty(message = "At least one book must be returned")
    private List<Integer> bookIds;

    @NotNull(message = "Librarian ID is required")
    @Positive(message = "Librarian ID must be positive")
    private Integer librarianId;
}