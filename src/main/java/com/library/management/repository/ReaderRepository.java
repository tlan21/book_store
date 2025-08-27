package com.library.management.repository;

import com.library.management.entity.Reader;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Repository interface for Reader entity operations
 * 
 * @author Library Management Team
 * @version 1.0.0
 */
@Repository
public interface ReaderRepository extends JpaRepository<Reader, Integer> {

    /**
     * Find reader by email
     */
    Optional<Reader> findByEmail(String email);

    /**
     * Find readers by name containing search term
     */
    @Query("SELECT r FROM Reader r WHERE LOWER(r.name) LIKE LOWER(CONCAT('%', :name, '%'))")
    List<Reader> findByNameContainingIgnoreCase(@Param("name") String name);

    /**
     * Find readers with total fines greater than specified amount
     */
    @Query("SELECT r FROM Reader r WHERE r.totalFines > :amount ORDER BY r.totalFines DESC")
    List<Reader> findReadersWithFinesGreaterThan(@Param("amount") Integer amount);

    /**
     * Find readers with overdue books
     */
    @Query("SELECT DISTINCT r FROM Reader r " +
           "JOIN r.borrowSessions bs " +
           "WHERE bs.returnDate IS NULL AND bs.dueDate < :currentDate")
    List<Reader> findReadersWithOverdueBooks(@Param("currentDate") LocalDate currentDate);

    /**
     * Find readers registered within date range
     */
    @Query("SELECT r FROM Reader r WHERE r.registrationDate BETWEEN :startDate AND :endDate")
    List<Reader> findReadersRegisteredBetween(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);

    /**
     * Find readers with active borrow sessions
     */
    @Query("SELECT DISTINCT r FROM Reader r " +
           "JOIN r.borrowSessions bs " +
           "WHERE bs.returnDate IS NULL")
    List<Reader> findReadersWithActiveBorrowSessions();

    /**
     * Count active borrowed books by reader
     */
    @Query("SELECT SUM(bs.totalBooks) FROM BorrowSessions bs " +
           "WHERE bs.readerId = :readerId AND bs.returnDate IS NULL")
    Integer countActiveBorrowedBooks(@Param("readerId") Integer readerId);

    /**
     * Update reader total fines
     */
    @Modifying
    @Transactional
    @Query("UPDATE Reader r SET r.totalFines = :totalFines WHERE r.id = :readerId")
    int updateTotalFines(@Param("readerId") Integer readerId, @Param("totalFines") Integer totalFines);

    /**
     * Find readers with most borrowed books
     */
    @Query("SELECT r.name, COUNT(bs) as sessionCount, SUM(bs.totalBooks) as totalBooks " +
           "FROM Reader r " +
           "JOIN r.borrowSessions bs " +
           "GROUP BY r.id, r.name " +
           "ORDER BY totalBooks DESC")
    List<Object[]> findReadersWithMostBorrowedBooks();

    /**
     * Find readers by age range
     */
    @Query("SELECT r FROM Reader r WHERE " +
           "EXTRACT(YEAR FROM :currentDate) - EXTRACT(YEAR FROM r.dateOfBirth) BETWEEN :minAge AND :maxAge")
    List<Reader> findReadersByAgeRange(@Param("minAge") int minAge, @Param("maxAge") int maxAge, @Param("currentDate") LocalDate currentDate);

    /**
     * Find readers with room bookings
     */
    @Query("SELECT DISTINCT r FROM Reader r " +
           "JOIN r.roomBookings rb " +
           "WHERE rb.bookingDate = :date")
    List<Reader> findReadersWithRoomBookingsOnDate(@Param("date") LocalDate date);

    /**
     * Find top readers by fine amount (descending)
     */
    @Query("SELECT r.name, r.email, r.totalFines, " +
           "(SELECT COUNT(bs) FROM BorrowSessions bs WHERE bs.readerId = r.id AND bs.returnDate IS NULL AND bs.dueDate < :currentDate) as overdueBooks " +
           "FROM Reader r WHERE r.totalFines > 0 ORDER BY r.totalFines DESC")
    List<Object[]> findReadersOrderedByFines(@Param("currentDate") LocalDate currentDate);

    /**
     * Count readers registered by month
     */
    @Query("SELECT FUNCTION('YEAR', r.registrationDate) as year, FUNCTION('MONTH', r.registrationDate) as month, " +
           "COUNT(r) as monthlyRegistrations " +
           "FROM Reader r " +
           "GROUP BY FUNCTION('YEAR', r.registrationDate), FUNCTION('MONTH', r.registrationDate) " +
           "ORDER BY year DESC, month DESC")
    List<Object[]> findMonthlyRegistrationCounts();

    /**
     * Find readers who can borrow more books (less than 50 active borrows)
     */
    @Query("SELECT r FROM Reader r WHERE " +
           "(SELECT COALESCE(SUM(bs.totalBooks), 0) FROM BorrowSessions bs " +
           "WHERE bs.readerId = r.id AND bs.returnDate IS NULL) < 50")
    List<Reader> findReadersWhoCanBorrowMore();

    /**
     * Check if reader exists by email
     */
    boolean existsByEmail(String email);

    /**
     * Find readers by phone number
     */
    Optional<Reader> findByPhone(String phone);

    /**
     * Find most active readers
     */
    @Query("SELECT r.name, r.email, COUNT(bs) as totalBorrows, " +
           "(SELECT COUNT(bs2) FROM BorrowSessions bs2 WHERE bs2.readerId = r.id AND bs2.returnDate IS NULL) as activeBorrows " +
           "FROM Reader r " +
           "LEFT JOIN r.borrowSessions bs " +
           "GROUP BY r.id, r.name, r.email " +
           "ORDER BY totalBorrows DESC")
    List<Object[]> findMostActiveReaders();
}