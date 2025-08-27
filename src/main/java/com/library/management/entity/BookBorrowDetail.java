package com.library.management.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.EqualsAndHashCode;

import java.time.LocalDate;

/**
 * BookBorrowDetail entity representing individual book borrowing details
 * 
 * @author Library Management Team
 * @version 1.0.0
 */
@Entity
@Table(name = "book_borrow_detail")
@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class BookBorrowDetail {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    private Integer id;

    @NotNull(message = "Book ID is required")
    @Column(name = "bookid", nullable = false)
    private Integer bookId;

    @NotNull(message = "Borrow sessions ID is required")
    @Column(name = "borrow_sessionsid", nullable = false)
    private Integer borrowSessionsId;

    @NotNull(message = "Bill detail ID is required")
    @Column(name = "bill_detailid", nullable = false)
    private Integer billDetailId;

    @NotNull(message = "Book title ID is required")
    @Column(name = "book_titleid", nullable = false)
    private Integer bookTitleId;

    @NotNull(message = "Due date is required")
    @Column(name = "due_date", nullable = false)
    private LocalDate dueDate;

    @NotNull(message = "Fine amount is required")
    @Column(name = "fine_amount", nullable = false)
    private Integer fineAmount;

    // Many-to-one relationship with Book
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bookid", referencedColumnName = "id", insertable = false, updatable = false)
    private Book book;

    // Many-to-one relationship with BorrowSessions
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "borrow_sessionsid", referencedColumnName = "id", insertable = false, updatable = false)
    private BorrowSessions borrowSessions;

    // Many-to-one relationship with BillDetail
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "bill_detailid", referencedColumnName = "id", insertable = false, updatable = false)
    private BillDetail billDetail;

    // Many-to-one relationship with BookTitle
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "book_titleid", referencedColumnName = "id", insertable = false, updatable = false)
    private BookTitle bookTitle;

    /**
     * Constructor without relationships to avoid circular references
     */
    public BookBorrowDetail(Integer bookId, Integer borrowSessionsId, Integer billDetailId, 
                           Integer bookTitleId, LocalDate dueDate, Integer fineAmount) {
        this.bookId = bookId;
        this.borrowSessionsId = borrowSessionsId;
        this.billDetailId = billDetailId;
        this.bookTitleId = bookTitleId;
        this.dueDate = dueDate;
        this.fineAmount = fineAmount != null ? fineAmount : 0;
    }

    /**
     * Check if this book borrowing detail is overdue
     */
    public boolean isOverdue() {
        return LocalDate.now().isAfter(dueDate);
    }

    /**
     * Calculate days overdue
     */
    public long getDaysOverdue() {
        if (!isOverdue()) {
            return 0;
        }
        return java.time.temporal.ChronoUnit.DAYS.between(dueDate, LocalDate.now());
    }
}