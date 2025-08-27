package com.library.management.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

/**
 * DTO for Book response data
 * 
 * @author Library Management Team
 * @version 1.0.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class BookResponseDTO {

    private Integer id;
    private Integer code;
    private LocalDate acquisitionDate;
    private Integer status;
    private String statusText;
    private Integer lifespanMonthsLeft;
    private Integer bookTitleId;
    private String bookTitle;
    private String authorName;
    private String categoryName;
    private String publisher;
    private String publishYear;
    private Boolean isExpiringSoon; // less than 24 months
    private LocalDate currentDueDate; // if currently borrowed
    private String currentBorrowerName; // if currently borrowed

    /**
     * Constructor for basic book info
     */
    public BookResponseDTO(Integer id, Integer code, LocalDate acquisitionDate, Integer status, 
                          Integer lifespanMonthsLeft, Integer bookTitleId) {
        this.id = id;
        this.code = code;
        this.acquisitionDate = acquisitionDate;
        this.status = status;
        this.lifespanMonthsLeft = lifespanMonthsLeft;
        this.bookTitleId = bookTitleId;
        this.isExpiringSoon = lifespanMonthsLeft != null && lifespanMonthsLeft < 24;
        this.statusText = getStatusText(status);
    }

    private String getStatusText(Integer status) {
        if (status == null) return "Unknown";
        return switch (status) {
            case 1 -> "Available";
            case 2 -> "Borrowed";
            case 3 -> "Damaged";
            case 4 -> "Lost";
            case 5 -> "Expired";
            default -> "Unknown";
        };
    }
}