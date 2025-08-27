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
 * BorrowSessions entity representing borrowing sessions in the library system
 * 
 * @author Library Management Team
 * @version 1.0.0
 */
@Entity
@Table(name = "borrow_sessions")
@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class BorrowSessions {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    private Integer id;

    @NotNull(message = "Reader ID is required")
    @Column(name = "readerid", nullable = false)
    private Integer readerId;

    @NotNull(message = "Librarian ID is required")
    @Column(name = "librarianid", nullable = false)
    private Integer librarianId;

    @NotNull(message = "Borrow date is required")
    @Column(name = "borrow_date", nullable = false)
    private LocalDate borrowDate;

    @Column(name = "due_date")
    private LocalDate dueDate;

    @Column(name = "return_date")
    private LocalDate returnDate;

    @NotNull(message = "Total books is required")
    @Column(name = "total_books", nullable = false)
    private Integer totalBooks;

    @NotNull(message = "Total fine is required")
    @Column(name = "total_fine", nullable = false)
    private Integer totalFine;

    // Many-to-one relationship with Reader
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "readerid", referencedColumnName = "id", insertable = false, updatable = false)
    private Reader reader;

    // Many-to-one relationship with Librarian
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "librarianid", referencedColumnName = "id", insertable = false, updatable = false)
    private Librarian librarian;

    // One-to-many relationship with BookBorrowDetail
    @OneToMany(mappedBy = "borrowSessions", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    private Set<BookBorrowDetail> bookBorrowDetails;

    /**
     * Constructor without collections to avoid circular references
     */
    public BorrowSessions(Integer readerId, Integer librarianId, LocalDate borrowDate, 
                         LocalDate dueDate, Integer totalBooks, Integer totalFine) {
        this.readerId = readerId;
        this.librarianId = librarianId;
        this.borrowDate = borrowDate;
        this.dueDate = dueDate;
        this.totalBooks = totalBooks != null ? totalBooks : 0;
        this.totalFine = totalFine != null ? totalFine : 0;
    }

    /**
     * Check if the session is overdue
     */
    public boolean isOverdue() {
        return returnDate == null && dueDate != null && LocalDate.now().isAfter(dueDate);
    }

    /**
     * Check if the session is completed (books returned)
     */
    public boolean isCompleted() {
        return returnDate != null;
    }
}