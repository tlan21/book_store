package com.library.management.dto.request;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

/**
 * DTO for Book creation and update requests
 * 
 * @author Library Management Team
 * @version 1.0.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class BookRequestDTO {

    @NotNull(message = "Book code is required")
    private Integer code;

    @NotNull(message = "Acquisition date is required")
    private LocalDate acquisitionDate;

    @NotNull(message = "Status is required")
    @Positive(message = "Status must be positive")
    private Integer status;

    @NotNull(message = "Lifespan months left is required")
    @Positive(message = "Lifespan months left must be positive")
    private Integer lifespanMonthsLeft;

    @NotNull(message = "Book title ID is required")
    @Positive(message = "Book title ID must be positive")
    private Integer bookTitleId;
}