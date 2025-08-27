package com.library.management.repository;

import com.library.management.entity.BookBorrowDetail;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

/**
 * Repository interface for BookBorrowDetail entity operations
 * 
 * @author Library Management Team
 * @version 1.0.0
 */
@Repository
public interface BookBorrowDetailRepository extends JpaRepository<BookBorrowDetail, Integer> {

    /**
     * Find book borrow details by borrow session ID
     */
    List<BookBorrowDetail> findByBorrowSessionsId(Integer borrowSessionsId);

    /**
     * Find book borrow details by book ID
     */
    List<BookBorrowDetail> findByBookId(Integer bookId);

    /**
     * Find book borrow details by book title ID
     */
    List<BookBorrowDetail> findByBookTitleId(Integer bookTitleId);

    /**
     * Find currently borrowed books (sessions not returned)
     */
    @Query("SELECT bbd FROM BookBorrowDetail bbd " +
           "JOIN bbd.borrowSessions bs " +
           "WHERE bs.returnDate IS NULL " +
           "ORDER BY bbd.dueDate ASC")
    List<BookBorrowDetail> findCurrentlyBorrowedBooks();

    /**
     * Find overdue book borrow details
     */
    @Query("SELECT bbd FROM BookBorrowDetail bbd " +
           "JOIN bbd.borrowSessions bs " +
           "WHERE bs.returnDate IS NULL AND bbd.dueDate < :currentDate " +
           "ORDER BY bbd.dueDate ASC")
    List<BookBorrowDetail> findOverdueBooks(@Param("currentDate") LocalDate currentDate);

    /**
     * Find books due within specified days
     */
    @Query("SELECT bbd FROM BookBorrowDetail bbd " +
           "JOIN bbd.borrowSessions bs " +
           "WHERE bs.returnDate IS NULL AND bbd.dueDate BETWEEN :currentDate AND :futureDate " +
           "ORDER BY bbd.dueDate ASC")
    List<BookBorrowDetail> findBooksDueSoon(@Param("currentDate") LocalDate currentDate, @Param("futureDate") LocalDate futureDate);

    /**
     * Find books with fines
     */
    @Query("SELECT bbd FROM BookBorrowDetail bbd WHERE bbd.fineAmount > 0")
    List<BookBorrowDetail> findBooksWithFines();

    /**
     * Find most borrowed book titles ordered by borrow count
     */
    @Query("SELECT bt.title, COUNT(bbd) as borrowCount " +
           "FROM BookBorrowDetail bbd " +
           "JOIN bbd.bookTitle bt " +
           "GROUP BY bt.id, bt.title " +
           "ORDER BY borrowCount DESC")
    List<Object[]> findMostBorrowedBookTitles();

    /**
     * Find book borrow history by reader ID
     */
    @Query("SELECT bbd FROM BookBorrowDetail bbd " +
           "JOIN bbd.borrowSessions bs " +
           "WHERE bs.readerId = :readerId " +
           "ORDER BY bs.borrowDate DESC")
    List<BookBorrowDetail> findBorrowHistoryByReader(@Param("readerId") Integer readerId);

    /**
     * Calculate total fine amount for a reader
     */
    @Query("SELECT SUM(bbd.fineAmount) FROM BookBorrowDetail bbd " +
           "JOIN bbd.borrowSessions bs " +
           "WHERE bs.readerId = :readerId")
    Long calculateTotalFinesByReader(@Param("readerId") Integer readerId);

    /**
     * Find books by category with borrow statistics
     */
    @Query("SELECT bc.name, COUNT(bbd) as borrowCount, AVG(bbd.fineAmount) as avgFine " +
           "FROM BookBorrowDetail bbd " +
           "JOIN bbd.bookTitle bt " +
           "JOIN bt.bookCategories bc " +
           "GROUP BY bc.id, bc.name " +
           "ORDER BY borrowCount DESC")
    List<Object[]> findBorrowStatisticsByCategory();

    /**
     * Find overdue books ordered by days overdue
     */
    @Query("SELECT bbd, bs.reader.name, bt.title, " +
           "(:currentDate - bbd.dueDate) as daysOverdue " +
           "FROM BookBorrowDetail bbd " +
           "JOIN bbd.borrowSessions bs " +
           "JOIN bbd.bookTitle bt " +
           "WHERE bs.returnDate IS NULL AND bbd.dueDate < :currentDate " +
           "ORDER BY daysOverdue DESC")
    List<Object[]> findBooksOrderedByOverdueDays(@Param("currentDate") LocalDate currentDate);

    /**
     * Find active borrow details by reader with due dates
     */
    @Query("SELECT bbd FROM BookBorrowDetail bbd " +
           "JOIN bbd.borrowSessions bs " +
           "WHERE bs.readerId = :readerId AND bs.returnDate IS NULL " +
           "ORDER BY bbd.dueDate ASC")
    List<BookBorrowDetail> findActiveBorrowsByReader(@Param("readerId") Integer readerId);

    /**
     * Count books borrowed by month
     */
    @Query("SELECT FUNCTION('YEAR', bs.borrowDate) as year, FUNCTION('MONTH', bs.borrowDate) as month, " +
           "COUNT(bbd) as monthlyBorrows " +
           "FROM BookBorrowDetail bbd " +
           "JOIN bbd.borrowSessions bs " +
           "GROUP BY FUNCTION('YEAR', bs.borrowDate), FUNCTION('MONTH', bs.borrowDate) " +
           "ORDER BY year DESC, month DESC")
    List<Object[]> findMonthlyBorrowCounts();

    /**
     * Find popular authors by borrow count
     */
    @Query("SELECT a.name, COUNT(bbd) as borrowCount " +
           "FROM BookBorrowDetail bbd " +
           "JOIN bbd.bookTitle bt " +
           "JOIN bt.author a " +
           "GROUP BY a.id, a.name " +
           "ORDER BY borrowCount DESC")
    List<Object[]> findPopularAuthorsByBorrowCount();
}