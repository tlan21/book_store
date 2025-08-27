package com.library.management.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.EqualsAndHashCode;

import java.util.Set;

/**
 * BookTitle entity representing book titles in the library system
 * 
 * @author Library Management Team
 * @version 1.0.0
 */
@Entity
@Table(name = "book_titles")
@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class BookTitle {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    private Integer id;

    @NotBlank(message = "Title is required")
    @Size(max = 255, message = "Title must not exceed 255 characters")
    @Column(name = "title", nullable = false, length = 255)
    private String title;

    @NotBlank(message = "Publisher is required")
    @Size(max = 255, message = "Publisher must not exceed 255 characters")
    @Column(name = "publisher", nullable = false, length = 255)
    private String publisher;

    @Size(max = 255, message = "Publish year must not exceed 255 characters")
    @Column(name = "publish_year", length = 255)
    private String publishYear;

    @Size(max = 255, message = "Description must not exceed 255 characters")
    @Column(name = "description", length = 255)
    private String description;

    @NotNull(message = "Author ID is required")
    @Column(name = "authorid", nullable = false)
    private Integer authorId;

    @NotNull(message = "Book categories ID is required")
    @Column(name = "book_categoriesid", nullable = false)
    private Integer bookCategoriesId;

    // Many-to-one relationship with Author
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "authorid", referencedColumnName = "id", insertable = false, updatable = false)
    private Author author;

    // Many-to-one relationship with BookCategories
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "book_categoriesid", referencedColumnName = "id", insertable = false, updatable = false)
    private BookCategories bookCategories;

    // One-to-many relationship with Book
    @OneToMany(mappedBy = "bookTitle", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    private Set<Book> books;

    /**
     * Constructor without collections to avoid circular references
     */
    public BookTitle(String title, String publisher, String publishYear, String description, 
                    Integer authorId, Integer bookCategoriesId) {
        this.title = title;
        this.publisher = publisher;
        this.publishYear = publishYear;
        this.description = description;
        this.authorId = authorId;
        this.bookCategoriesId = bookCategoriesId;
    }
}