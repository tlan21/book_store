package com.library.management.service;

import com.library.management.dto.request.BookRequestDTO;
import com.library.management.dto.response.BookResponseDTO;
import com.library.management.entity.Book;

import java.util.List;

/**
 * Service interface for Book operations
 * 
 * @author Library Management Team
 * @version 1.0.0
 */
public interface BookService {

    /**
     * Create a new book
     */
    BookResponseDTO createBook(BookRequestDTO requestDTO);

    /**
     * Update an existing book
     */
    BookResponseDTO updateBook(Integer id, BookRequestDTO requestDTO);

    /**
     * Get book by ID
     */
    BookResponseDTO getBookById(Integer id);

    /**
     * Get all books with pagination and filtering
     */
    List<BookResponseDTO> getAllBooks(Integer page, Integer size, String status, String category, String author);

    /**
     * Get available books
     */
    List<BookResponseDTO> getAvailableBooks();

    /**
     * Get borrowed books
     */
    List<BookResponseDTO> getBorrowedBooks();

    /**
     * Get books expiring soon (less than 24 months)
     */
    List<BookResponseDTO> getBooksExpiringSoon();

    /**
     * Get books by category
     */
    List<BookResponseDTO> getBooksByCategory(String categoryName);

    /**
     * Get books by author
     */
    List<BookResponseDTO> getBooksByAuthor(String authorName);

    /**
     * Search books by title
     */
    List<BookResponseDTO> searchBooksByTitle(String title);

    /**
     * Delete a book
     */
    void deleteBook(Integer id);

    /**
     * Update book status (e.g., mark as borrowed, returned, damaged)
     */
    BookResponseDTO updateBookStatus(Integer id, Integer status);

    /**
     * Decrease book lifespan (called when book is borrowed)
     */
    void decreaseBookLifespan(Integer bookId, Integer months);

    /**
     * Check if book is available for borrowing
     */
    boolean isBookAvailable(Integer bookId);

    /**
     * Get books by book title ID
     */
    List<BookResponseDTO> getBooksByTitleId(Integer bookTitleId);

    /**
     * Count books by status
     */
    List<Object[]> getBookCountByStatus();
}