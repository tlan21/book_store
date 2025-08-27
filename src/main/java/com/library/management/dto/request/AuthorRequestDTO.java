package com.library.management.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

/**
 * DTO for Author creation and update requests
 * 
 * @author Library Management Team
 * @version 1.0.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AuthorRequestDTO {

    @NotBlank(message = "Author name is required")
    @Size(max = 255, message = "Author name must not exceed 255 characters")
    private String name;

    @Size(max = 255, message = "Bio must not exceed 255 characters")
    private String bio;

    private LocalDate birthDate;
    
    private LocalDate deathDate;

    @Size(max = 255, message = "Nationality must not exceed 255 characters")
    private String nationality;
}