package com.library.management.repository;

import com.library.management.entity.Author;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for Author entity operations
 * 
 * @author Library Management Team
 * @version 1.0.0
 */
@Repository
public interface AuthorRepository extends JpaRepository<Author, Integer> {

    /**
     * Find authors by name containing the search term (case-insensitive)
     */
    @Query("SELECT a FROM Author a WHERE LOWER(a.name) LIKE LOWER(CONCAT('%', :name, '%'))")
    List<Author> findByNameContainingIgnoreCase(@Param("name") String name);

    /**
     * Find authors by nationality
     */
    List<Author> findByNationalityIgnoreCase(String nationality);

    /**
     * Find author by email (if email field exists)
     */
    Optional<Author> findByName(String name);

    /**
     * Find authors who have written books in a specific category
     */
    @Query("SELECT DISTINCT a FROM Author a " +
           "JOIN a.bookTitles bt " +
           "JOIN bt.bookCategories bc " +
           "WHERE bc.name = :categoryName")
    List<Author> findAuthorsByBookCategory(@Param("categoryName") String categoryName);

    /**
     * Find most popular authors by number of book borrowings
     */
    @Query("SELECT a, COUNT(bbd) as borrowCount FROM Author a " +
           "JOIN a.bookTitles bt " +
           "JOIN bt.books b " +
           "JOIN b.bookBorrowDetails bbd " +
           "GROUP BY a.id, a.name " +
           "ORDER BY borrowCount DESC")
    List<Object[]> findMostPopularAuthors();

    /**
     * Find authors with books that are currently borrowed
     */
    @Query("SELECT DISTINCT a FROM Author a " +
           "JOIN a.bookTitles bt " +
           "JOIN bt.books b " +
           "JOIN b.bookBorrowDetails bbd " +
           "JOIN bbd.borrowSessions bs " +
           "WHERE bs.returnDate IS NULL")
    List<Author> findAuthorsWithBorrowedBooks();

    /**
     * Count total books by author
     */
    @Query("SELECT a, COUNT(b) as bookCount FROM Author a " +
           "JOIN a.bookTitles bt " +
           "JOIN bt.books b " +
           "GROUP BY a.id " +
           "ORDER BY bookCount DESC")
    List<Object[]> countBooksByAuthor();
}