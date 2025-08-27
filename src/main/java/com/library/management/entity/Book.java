package com.library.management.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;
import java.util.Set;

/**
 * Book entity representing individual books in the library system
 * 
 * @author Library Management Team
 * @version 1.0.0
 */
@Entity
@Table(name = "book")
@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class Book {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    private Integer id;

    @NotNull(message = "Book code is required")
    @Column(name = "code", nullable = false)
    private Integer code;

    @NotNull(message = "Acquisition date is required")
    @Column(name = "acquisition_date", nullable = false)
    private LocalDate acquisitionDate;

    @NotNull(message = "Status is required")
    @Column(name = "status", nullable = false)
    private Integer status;

    @NotNull(message = "Lifespan months left is required")
    @Column(name = "lifespan_months_left", nullable = false)
    private Integer lifespanMonthsLeft;

    @NotNull(message = "Book title ID is required")
    @Column(name = "book_titleid", nullable = false)
    private Integer bookTitleId;

    // Many-to-one relationship with BookTitle
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "book_titleid", referencedColumnName = "id", insertable = false, updatable = false)
    private BookTitle bookTitle;

    // Many-to-one relationship with BookShelves
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumns({
        @JoinColumn(name = "book_titleid", referencedColumnName = "id", insertable = false, updatable = false)
    })
    private BookShelves bookShelves;

    // One-to-many relationship with BookBorrowDetail
    @OneToMany(mappedBy = "book", fetch = FetchType.LAZY)
    private Set<BookBorrowDetail> bookBorrowDetails;

    /**
     * Constructor without collections to avoid circular references
     */
    public Book(Integer code, LocalDate acquisitionDate, Integer status, 
               Integer lifespanMonthsLeft, Integer bookTitleId) {
        this.code = code;
        this.acquisitionDate = acquisitionDate;
        this.status = status;
        this.lifespanMonthsLeft = lifespanMonthsLeft;
        this.bookTitleId = bookTitleId;
    }

    /**
     * Enum for book status
     */
    public enum BookStatus {
        AVAILABLE(1),
        BORROWED(2),
        DAMAGED(3),
        LOST(4),
        EXPIRED(5);

        private final int value;

        BookStatus(int value) {
            this.value = value;
        }

        public int getValue() {
            return value;
        }

        public static BookStatus fromValue(int value) {
            for (BookStatus status : BookStatus.values()) {
                if (status.getValue() == value) {
                    return status;
                }
            }
            throw new IllegalArgumentException("Invalid book status value: " + value);
        }
    }
}