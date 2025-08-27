package com.library.management.service;

import com.library.management.dto.request.BorrowRequestDTO;
import com.library.management.dto.request.ReturnBookRequestDTO;
import com.library.management.dto.response.BorrowSessionResponseDTO;

import java.time.LocalDate;
import java.util.List;

/**
 * Service interface for Borrowing operations
 * 
 * @author Library Management Team
 * @version 1.0.0
 */
public interface BorrowService {

    /**
     * Create a new borrow session
     * Business rules:
     * - Reader can borrow max 10 books per session
     * - Reader can have max 50 books borrowed at any time
     * - Books must be available (status = 1)
     * - Each book lifespan decreases by 1 month when borrowed
     */
    BorrowSessionResponseDTO borrowBooks(BorrowRequestDTO requestDTO);

    /**
     * Return books from a borrow session
     * Business rules:
     * - Calculate late fees based on book category and days overdue
     * - Update book status to available
     * - Update session return date and total fine
     */
    BorrowSessionResponseDTO returnBooks(ReturnBookRequestDTO requestDTO);

    /**
     * Get borrow session by ID
     */
    BorrowSessionResponseDTO getBorrowSessionById(Integer id);

    /**
     * Get all borrow sessions by reader
     */
    List<BorrowSessionResponseDTO> getBorrowSessionsByReader(Integer readerId);

    /**
     * Get active borrow sessions (not returned yet)
     */
    List<BorrowSessionResponseDTO> getActiveBorrowSessions();

    /**
     * Get overdue borrow sessions
     */
    List<BorrowSessionResponseDTO> getOverdueBorrowSessions();

    /**
     * Get borrow sessions within date range
     */
    List<BorrowSessionResponseDTO> getBorrowSessionsBetween(LocalDate startDate, LocalDate endDate);

    /**
     * Get currently borrowed books ordered by due date
     */
    List<BorrowSessionResponseDTO.BookBorrowDetailDTO> getCurrentlyBorrowedBooks();

    /**
     * Get overdue books ordered by days overdue
     */
    List<BorrowSessionResponseDTO.BookBorrowDetailDTO> getOverdueBooks();

    /**
     * Get books due soon (within next 7 days)
     */
    List<BorrowSessionResponseDTO.BookBorrowDetailDTO> getBooksDueSoon();

    /**
     * Calculate late fee for a book based on category and days overdue
     */
    Integer calculateLateFee(Integer bookTitleId, Integer daysOverdue);

    /**
     * Check if reader can borrow more books
     */
    boolean canReaderBorrowBooks(Integer readerId, Integer bookCount);

    /**
     * Get active borrowed book count for reader
     */
    Integer getActiveBorrowedBookCount(Integer readerId);

    /**
     * Get readers with overdue books ordered by fine amount
     */
    List<Object[]> getReadersWithOverdueBooks();

    /**
     * Get most borrowed book titles
     */
    List<Object[]> getMostBorrowedBookTitles();

    /**
     * Extend due date for borrowed books (admin function)
     */
    BorrowSessionResponseDTO extendDueDate(Integer sessionId, LocalDate newDueDate);
}