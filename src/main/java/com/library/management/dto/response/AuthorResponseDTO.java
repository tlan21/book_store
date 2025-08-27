package com.library.management.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.util.List;

/**
 * DTO for Author response data
 * 
 * @author Library Management Team
 * @version 1.0.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AuthorResponseDTO {

    private Integer id;
    private String name;
    private String bio;
    private LocalDate birthDate;
    private LocalDate deathDate;
    private String nationality;
    private List<BookTitleSummaryDTO> bookTitles;
    private Integer totalBooksCount;
    private Integer totalBorrowCount;

    /**
     * Constructor without book titles for simple responses
     */
    public AuthorResponseDTO(Integer id, String name, String bio, LocalDate birthDate, 
                            LocalDate deathDate, String nationality) {
        this.id = id;
        this.name = name;
        this.bio = bio;
        this.birthDate = birthDate;
        this.deathDate = deathDate;
        this.nationality = nationality;
    }

    /**
     * Summary DTO for book titles
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class BookTitleSummaryDTO {
        private Integer id;
        private String title;
        private String publisher;
        private String publishYear;
        private Integer availableBooks;
        private Integer totalBooks;
    }
}