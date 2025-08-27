package com.library.management.repository;

import com.library.management.entity.BookTitle;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository interface for BookTitle entity operations
 */
@Repository
public interface BookTitleRepository extends JpaRepository<BookTitle, Integer> {

    List<BookTitle> findByAuthorId(Integer authorId);
    List<BookTitle> findByBookCategoriesId(Integer categoryId);
    
    @Query("SELECT bt FROM BookTitle bt WHERE LOWER(bt.title) LIKE LOWER(CONCAT('%', :title, '%'))")
    List<BookTitle> findByTitleContainingIgnoreCase(@Param("title") String title);
    
    @Query("SELECT bt FROM BookTitle bt WHERE LOWER(bt.publisher) LIKE LOWER(CONCAT('%', :publisher, '%'))")
    List<BookTitle> findByPublisherContainingIgnoreCase(@Param("publisher") String publisher);
    
    @Query("SELECT bt, COUNT(bbd) as borrowCount FROM BookTitle bt " +
           "JOIN bt.books b " +
           "JOIN b.bookBorrowDetails bbd " +
           "GROUP BY bt.id " +
           "ORDER BY borrowCount DESC")
    List<Object[]> findMostBorrowedBookTitles();
}