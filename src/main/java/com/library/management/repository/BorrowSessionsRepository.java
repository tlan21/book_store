package com.library.management.repository;

import com.library.management.entity.BorrowSessions;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

/**
 * Repository interface for BorrowSessions entity operations
 * 
 * @author Library Management Team
 * @version 1.0.0
 */
@Repository
public interface BorrowSessionsRepository extends JpaRepository<BorrowSessions, Integer> {

    /**
     * Find borrow sessions by reader ID
     */
    List<BorrowSessions> findByReaderId(Integer readerId);

    /**
     * Find borrow sessions by librarian ID
     */
    List<BorrowSessions> findByLibrarianId(Integer librarianId);

    /**
     * Find active borrow sessions (not returned yet)
     */
    @Query("SELECT bs FROM BorrowSessions bs WHERE bs.returnDate IS NULL")
    List<BorrowSessions> findActiveBorrowSessions();

    /**
     * Find overdue borrow sessions
     */
    @Query("SELECT bs FROM BorrowSessions bs WHERE bs.returnDate IS NULL AND bs.dueDate < :currentDate")
    List<BorrowSessions> findOverdueBorrowSessions(@Param("currentDate") LocalDate currentDate);

    /**
     * Find borrow sessions within date range
     */
    @Query("SELECT bs FROM BorrowSessions bs WHERE bs.borrowDate BETWEEN :startDate AND :endDate")
    List<BorrowSessions> findBorrowSessionsBetween(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);

    /**
     * Find completed borrow sessions (returned)
     */
    @Query("SELECT bs FROM BorrowSessions bs WHERE bs.returnDate IS NOT NULL")
    List<BorrowSessions> findCompletedBorrowSessions();

    /**
     * Find borrow sessions with fines
     */
    @Query("SELECT bs FROM BorrowSessions bs WHERE bs.totalFine > 0")
    List<BorrowSessions> findBorrowSessionsWithFines();

    /**
     * Find active sessions by reader
     */
    @Query("SELECT bs FROM BorrowSessions bs WHERE bs.readerId = :readerId AND bs.returnDate IS NULL")
    List<BorrowSessions> findActiveSessionsByReader(@Param("readerId") Integer readerId);

    /**
     * Count active borrowed books by reader
     */
    @Query("SELECT SUM(bs.totalBooks) FROM BorrowSessions bs WHERE bs.readerId = :readerId AND bs.returnDate IS NULL")
    Integer countActiveBorrowedBooksByReader(@Param("readerId") Integer readerId);

    /**
     * Find sessions due within specified days
     */
    @Query("SELECT bs FROM BorrowSessions bs WHERE bs.returnDate IS NULL AND bs.dueDate BETWEEN :currentDate AND :futureDate")
    List<BorrowSessions> findSessionsDueSoon(@Param("currentDate") LocalDate currentDate, @Param("futureDate") LocalDate futureDate);

    /**
     * Find readers with most borrowed books (by session count)
     */
    @Query("SELECT r.name, COUNT(bs) as sessionCount FROM BorrowSessions bs " +
           "JOIN bs.reader r " +
           "GROUP BY r.id, r.name " +
           "ORDER BY sessionCount DESC")
    List<Object[]> findReadersWithMostBorrowSessions();

    /**
     * Find readers with overdue books ordered by total fine amount
     */
    @Query("SELECT r.name, SUM(bs.totalFine) as totalFine, COUNT(bs) as overdueCount " +
           "FROM BorrowSessions bs " +
           "JOIN bs.reader r " +
           "WHERE bs.returnDate IS NULL AND bs.dueDate < :currentDate " +
           "GROUP BY r.id, r.name " +
           "ORDER BY totalFine DESC, overdueCount DESC")
    List<Object[]> findReadersWithOverdueBooks(@Param("currentDate") LocalDate currentDate);

    /**
     * Find daily borrow statistics
     */
    @Query("SELECT bs.borrowDate, COUNT(bs) as dailyBorrows, SUM(bs.totalBooks) as totalBooks " +
           "FROM BorrowSessions bs " +
           "WHERE bs.borrowDate BETWEEN :startDate AND :endDate " +
           "GROUP BY bs.borrowDate " +
           "ORDER BY bs.borrowDate")
    List<Object[]> findDailyBorrowStatistics(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);

    /**
     * Find monthly borrow statistics
     */
    @Query("SELECT FUNCTION('YEAR', bs.borrowDate) as year, FUNCTION('MONTH', bs.borrowDate) as month, " +
           "COUNT(bs) as monthlyBorrows, SUM(bs.totalBooks) as totalBooks " +
           "FROM BorrowSessions bs " +
           "GROUP BY FUNCTION('YEAR', bs.borrowDate), FUNCTION('MONTH', bs.borrowDate) " +
           "ORDER BY year DESC, month DESC")
    List<Object[]> findMonthlyBorrowStatistics();

    /**
     * Find monthly borrow statistics within date range
     */
    @Query("SELECT FUNCTION('YEAR', bs.borrowDate) as year, FUNCTION('MONTH', bs.borrowDate) as month, " +
           "COUNT(bs) as borrowCount, SUM(bs.totalBooks) as booksCount " +
           "FROM BorrowSessions bs " +
           "WHERE bs.borrowDate BETWEEN :startDate AND :endDate " +
           "GROUP BY FUNCTION('YEAR', bs.borrowDate), FUNCTION('MONTH', bs.borrowDate) " +
           "ORDER BY year, month")
    List<Object[]> findMonthlyBorrowingStats(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);

    /**
     * Find active readers
     */
    @Query("SELECT DISTINCT r.name, r.email " +
           "FROM BorrowSessions bs " +
           "JOIN bs.reader r " +
           "WHERE bs.returnDate IS NULL")
    List<Object[]> findActiveReaders();

    /**
     * Find readers with fines
     */
    @Query("SELECT DISTINCT r.name, r.email " +
           "FROM BorrowSessions bs " +
           "JOIN bs.reader r " +
           "WHERE bs.totalFine > 0")
    List<Object[]> findReadersWithFines();

    /**
     * Find overdue sessions as objects
     */
    @Query("SELECT bs FROM BorrowSessions bs WHERE bs.returnDate IS NULL AND bs.dueDate < CURRENT_DATE")
    List<BorrowSessions> findOverdueBorrowSessions();

    /**
     * Find active sessions as objects for statistics
     */
    @Query("SELECT bs FROM BorrowSessions bs WHERE bs.returnDate IS NULL")
    List<Object[]> findActiveBorrowSessionsAsObjects();

    /**
     * Find detailed overdue books
     */
    @Query("SELECT bt.title, a.name, r.name, bs.dueDate, bs.totalFine " +
           "FROM BorrowSessions bs " +
           "JOIN bs.reader r " +
           "JOIN BookBorrowDetail bbd ON bbd.borrowSessionsId = bs.id " +
           "JOIN Book b ON b.id = bbd.bookId " +
           "JOIN b.bookTitle bt " +
           "JOIN bt.author a " +
           "WHERE bs.returnDate IS NULL AND bs.dueDate < CURRENT_DATE " +
           "ORDER BY bs.dueDate ASC")
    List<Object[]> findDetailedOverdueBooks();

    /**
     * Find books due soon
     */
    @Query("SELECT bt.title, a.name, r.name, bs.dueDate " +
           "FROM BorrowSessions bs " +
           "JOIN bs.reader r " +
           "JOIN BookBorrowDetail bbd ON bbd.borrowSessionsId = bs.id " +
           "JOIN Book b ON b.id = bbd.bookId " +
           "JOIN b.bookTitle bt " +
           "JOIN bt.author a " +
           "WHERE bs.returnDate IS NULL AND bs.dueDate BETWEEN CURRENT_DATE AND :futureDate " +
           "ORDER BY bs.dueDate ASC")
    List<Object[]> findBooksDueSoon();

    /**
     * Find total fines collected
     */
    @Query("SELECT SUM(bs.totalFine) FROM BorrowSessions bs WHERE bs.returnDate IS NOT NULL")
    List<Object[]> findTotalFinesCollected();

    /**
     * Find pending fines
     */
    @Query("SELECT SUM(bs.totalFine) FROM BorrowSessions bs WHERE bs.returnDate IS NULL AND bs.totalFine > 0")
    List<Object[]> findPendingFines();

    /**
     * Find monthly revenue
     */
    @Query("SELECT FUNCTION('YEAR', bs.returnDate) as year, FUNCTION('MONTH', bs.returnDate) as month, " +
           "SUM(bs.totalFine) as fineRevenue, 0 as roomRevenue " +
           "FROM BorrowSessions bs " +
           "WHERE bs.returnDate IS NOT NULL AND bs.returnDate BETWEEN :startDate AND :endDate " +
           "GROUP BY FUNCTION('YEAR', bs.returnDate), FUNCTION('MONTH', bs.returnDate) " +
           "ORDER BY year, month")
    List<Object[]> findMonthlyRevenue(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);
}