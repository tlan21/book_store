package com.library.management.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.EqualsAndHashCode;

import java.util.Set;

/**
 * BookShelves entity representing book shelves in the library system
 * 
 * @author Library Management Team
 * @version 1.0.0
 */
@Entity
@Table(name = "book_shelves")
@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class BookShelves {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    private Integer id;

    @NotNull(message = "Shelf code is required")
    @Column(name = "code", nullable = false)
    private Integer code;

    @NotNull(message = "Location is required")
    @Column(name = "location", nullable = false)
    private Integer location;

    @NotNull(message = "Book categories ID is required")
    @Column(name = "book_categoriesid", nullable = false)
    private Integer bookCategoriesId;

    @NotNull(message = "Book categories ID2 is required")
    @Column(name = "book_categoriesid2", nullable = false)
    private Integer bookCategoriesId2;

    // Many-to-one relationship with BookCategories
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "book_categoriesid", referencedColumnName = "id", insertable = false, updatable = false)
    private BookCategories bookCategories;

    // One-to-many relationship with Book
    @OneToMany(mappedBy = "bookShelves", fetch = FetchType.LAZY)
    private Set<Book> books;

    /**
     * Constructor without collections to avoid circular references
     */
    public BookShelves(Integer code, Integer location, Integer bookCategoriesId, Integer bookCategoriesId2) {
        this.code = code;
        this.location = location;
        this.bookCategoriesId = bookCategoriesId;
        this.bookCategoriesId2 = bookCategoriesId2;
    }
}