package com.library.management.repository;

import com.library.management.entity.BookCategories;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for BookCategories entity operations
 */
@Repository
public interface BookCategoriesRepository extends JpaRepository<BookCategories, Integer> {

    Optional<BookCategories> findByName(String name);
    
    @Query("SELECT bc FROM BookCategories bc WHERE LOWER(bc.name) LIKE LOWER(CONCAT('%', :name, '%'))")
    List<BookCategories> findByNameContainingIgnoreCase(@Param("name") String name);
    
    @Query("SELECT bc, COUNT(bt) as titleCount FROM BookCategories bc " +
           "LEFT JOIN bc.bookTitles bt " +
           "GROUP BY bc.id " +
           "ORDER BY titleCount DESC")
    List<Object[]> findCategoriesWithBookCounts();

    /**
     * Find category statistics including book counts and borrow counts
     */
    @Query("SELECT bc.name, " +
           "COUNT(b) as totalBooks, " +
           "SUM(CASE WHEN b.status = 1 THEN 1 ELSE 0 END) as availableBooks, " +
           "COUNT(bbd) as borrowCount " +
           "FROM BookCategories bc " +
           "LEFT JOIN bc.bookTitles bt " +
           "LEFT JOIN bt.books b " +
           "LEFT JOIN BookBorrowDetail bbd ON bbd.bookId = b.id " +
           "GROUP BY bc.id, bc.name " +
           "ORDER BY totalBooks DESC")
    List<Object[]> findCategoryStatistics();
}