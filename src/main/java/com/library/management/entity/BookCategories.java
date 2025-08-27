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
 * BookCategories entity representing book categories in the library system
 * 
 * @author Library Management Team
 * @version 1.0.0
 */
@Entity
@Table(name = "book_categories")
@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class BookCategories {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    private Integer id;

    @NotBlank(message = "Category name is required")
    @Size(max = 255, message = "Category name must not exceed 255 characters")
    @Column(name = "name", nullable = false, length = 255)
    private String name;

    @Size(max = 255, message = "Description must not exceed 255 characters")
    @Column(name = "description", length = 255)
    private String description;

    @NotNull(message = "Default lifespan years is required")
    @Size(max = 255, message = "Default lifespan years must not exceed 255 characters")
    @Column(name = "default_lifespan_years", nullable = false, length = 255)
    private String defaultLifespanYears;

    @NotNull(message = "Late fee base is required")
    @Size(max = 255, message = "Late fee base must not exceed 255 characters")
    @Column(name = "late_fee_base", nullable = false, length = 255)
    private String lateFeeBase;

    @NotNull(message = "Late fee per day is required")
    @Size(max = 255, message = "Late fee per day must not exceed 255 characters")
    @Column(name = "late_fee_per_day", nullable = false, length = 255)
    private String lateFeePerDay;

    // One-to-many relationship with BookTitle
    @OneToMany(mappedBy = "bookCategories", fetch = FetchType.LAZY)
    private Set<BookTitle> bookTitles;

    // One-to-many relationship with BookShelves
    @OneToMany(mappedBy = "bookCategories", fetch = FetchType.LAZY)
    private Set<BookShelves> bookShelves;

    /**
     * Constructor without collections to avoid circular references
     */
    public BookCategories(String name, String description, String defaultLifespanYears, 
                         String lateFeeBase, String lateFeePerDay) {
        this.name = name;
        this.description = description;
        this.defaultLifespanYears = defaultLifespanYears;
        this.lateFeeBase = lateFeeBase;
        this.lateFeePerDay = lateFeePerDay;
    }
}