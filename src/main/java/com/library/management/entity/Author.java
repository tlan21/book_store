package com.library.management.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;
import java.util.Set;

/**
 * Author entity representing authors in the library system
 * 
 * @author Library Management Team
 * @version 1.0.0
 */
@Entity
@Table(name = "author")
@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class Author {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    private Integer id;

    @NotBlank(message = "Author name is required")
    @Size(max = 255, message = "Author name must not exceed 255 characters")
    @Column(name = "name", nullable = false, length = 255)
    private String name;

    @Size(max = 255, message = "Bio must not exceed 255 characters")
    @Column(name = "bio", length = 255)
    private String bio;

    @Column(name = "birth_date")
    private LocalDate birthDate;

    @Column(name = "death_date")
    private LocalDate deathDate;

    @Size(max = 255, message = "Nationality must not exceed 255 characters")
    @Column(name = "nationality", length = 255)
    private String nationality;

    // One-to-many relationship with BookTitle
    @OneToMany(mappedBy = "author", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    private Set<BookTitle> bookTitles;

    /**
     * Constructor without collections to avoid circular references
     */
    public Author(String name, String bio, LocalDate birthDate, String nationality) {
        this.name = name;
        this.bio = bio;
        this.birthDate = birthDate;
        this.nationality = nationality;
    }
}