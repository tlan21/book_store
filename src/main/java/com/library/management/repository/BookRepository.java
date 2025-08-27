package com.library.management.repository;

import com.library.management.entity.Book;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

/**
 * Repository interface for Book entity operations
 * 
 * @author Library Management Team
 * @version 1.0.0
 */
@Repository
public interface BookRepository extends JpaRepository<Book, Integer> {

    /**
     * Find books by status
     */
    List<Book> findByStatus(Integer status);

    /**
     * Find available books (status = 1)
     */
    @Query("SELECT b FROM Book b WHERE b.status = 1")
    List<Book> findAvailableBooks();

    /**
     * Find borrowed books (status = 2)
     */
    @Query("SELECT b FROM Book b WHERE b.status = 2")
    List<Book> findBorrowedBooks();

    /**
     * Find books by book title ID
     */
    List<Book> findByBookTitleId(Integer bookTitleId);

    /**
     * Find books with lifespan less than specified months
     */
    @Query("SELECT b FROM Book b WHERE b.lifespanMonthsLeft < :months")
    List<Book> findBooksExpiringSoon(@Param("months") Integer months);

    /**
     * Find books that are about to expire (less than 24 months) - for statistics
     */
    @Query("SELECT b.code, bt.title, a.name, b.lifespanMonthsLeft, b.status " +
           "FROM Book b " +
           "JOIN b.bookTitle bt " +
           "JOIN bt.author a " +
           "WHERE b.lifespanMonthsLeft < 24 ORDER BY b.lifespanMonthsLeft ASC")
    List<Object[]> findBooksExpiringSoon();

    /**
     * Count books by specific status
     */
    @Query("SELECT COUNT(b) FROM Book b WHERE b.status = :status")
    Integer countByStatus(@Param("status") String status);

    /**
     * Find expired books (lifespan <= 0)
     */
    @Query("SELECT b FROM Book b WHERE b.lifespanMonthsLeft <= 0")
    List<Book> findExpiredBooks();

    /**
     * Update book status
     */
    @Modifying
    @Transactional
    @Query("UPDATE Book b SET b.status = :status WHERE b.id = :bookId")
    int updateBookStatus(@Param("bookId") Integer bookId, @Param("status") Integer status);

    /**
     * Decrease book lifespan by specified months
     */
    @Modifying
    @Transactional
    @Query("UPDATE Book b SET b.lifespanMonthsLeft = b.lifespanMonthsLeft - :months WHERE b.id = :bookId")
    int decreaseBookLifespan(@Param("bookId") Integer bookId, @Param("months") Integer months);

    /**
     * Find books acquired within date range
     */
    @Query("SELECT b FROM Book b WHERE b.acquisitionDate BETWEEN :startDate AND :endDate")
    List<Book> findBooksAcquiredBetween(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);

    /**
     * Count books by status
     */
    @Query("SELECT b.status, COUNT(b) FROM Book b GROUP BY b.status")
    List<Object[]> countBooksByStatus();

    /**
     * Find books by category name
     */
    @Query("SELECT b FROM Book b " +
           "JOIN b.bookTitle bt " +
           "JOIN bt.bookCategories bc " +
           "WHERE bc.name = :categoryName")
    List<Book> findBooksByCategory(@Param("categoryName") String categoryName);

    /**
     * Find available books by category
     */
    @Query("SELECT b FROM Book b " +
           "JOIN b.bookTitle bt " +
           "JOIN bt.bookCategories bc " +
           "WHERE bc.name = :categoryName AND b.status = 1")
    List<Book> findAvailableBooksByCategory(@Param("categoryName") String categoryName);

    /**
     * Find books by author name
     */
    @Query("SELECT b FROM Book b " +
           "JOIN b.bookTitle bt " +
           "JOIN bt.author a " +
           "WHERE LOWER(a.name) LIKE LOWER(CONCAT('%', :authorName, '%'))")
    List<Book> findBooksByAuthor(@Param("authorName") String authorName);

    /**
     * Find books by title
     */
    @Query("SELECT b FROM Book b " +
           "JOIN b.bookTitle bt " +
           "WHERE LOWER(bt.title) LIKE LOWER(CONCAT('%', :title, '%'))")
    List<Book> findBooksByTitle(@Param("title") String title);

    /**
     * Count available books by book title
     */
    @Query("SELECT bt.title, COUNT(b) FROM Book b " +
           "JOIN b.bookTitle bt " +
           "WHERE b.status = 1 " +
           "GROUP BY bt.id, bt.title")
    List<Object[]> countAvailableBooksByTitle();
}