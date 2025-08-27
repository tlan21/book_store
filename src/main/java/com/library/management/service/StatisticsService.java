package com.library.management.service;

import com.library.management.dto.response.LibraryStatisticsDTO;

import java.time.LocalDate;
import java.util.List;

/**
 * Service interface for Library Statistics and Reports
 * 
 * @author Library Management Team
 * @version 1.0.0
 */
public interface StatisticsService {

    /**
     * Get comprehensive library statistics
     * 
     * @return Complete library statistics
     */
    LibraryStatisticsDTO getLibraryOverview();

    /**
     * Get book statistics
     * 
     * @return Book statistics including counts by status
     */
    LibraryStatisticsDTO.BookStatistics getBookStatistics();

    /**
     * Get reader statistics
     * 
     * @return Reader statistics including active, with fines, etc.
     */
    LibraryStatisticsDTO.ReaderStatistics getReaderStatistics();

    /**
     * Get borrowing statistics
     * 
     * @return Borrowing statistics including active, overdue, etc.
     */
    LibraryStatisticsDTO.BorrowingStatistics getBorrowingStatistics();

    /**
     * Get monthly borrowing report
     * 
     * @param startDate Start date (optional)
     * @param endDate End date (optional)
     * @return Monthly borrowing statistics
     */
    List<LibraryStatisticsDTO.MonthlyBorrowStats> getMonthlyBorrowingReport(LocalDate startDate, LocalDate endDate);

    /**
     * Get popular books report
     * 
     * @param limit Number of top books to return
     * @return List of popular books
     */
    List<LibraryStatisticsDTO.PopularBookDTO> getPopularBooksReport(Integer limit);

    /**
     * Get readers with highest fines
     * 
     * @param limit Number of top readers to return
     * @return List of readers with highest fines
     */
    List<LibraryStatisticsDTO.ReaderWithFinesDTO> getReadersWithHighestFines(Integer limit);

    /**
     * Get overdue books report
     * 
     * @return List of overdue books
     */
    List<LibraryStatisticsDTO.OverdueBookDTO> getOverdueBooksReport();

    /**
     * Get books due soon report
     * 
     * @return List of books due within 7 days
     */
    List<LibraryStatisticsDTO.BookDueSoonDTO> getBooksDueSoonReport();

    /**
     * Get books expiring soon report
     * 
     * @return List of books with lifespan < 24 months
     */
    List<Object> getBooksExpiringSoonReport();

    /**
     * Get room usage statistics
     * 
     * @return Room booking statistics
     */
    LibraryStatisticsDTO.RoomBookingStatistics getRoomStatistics();

    /**
     * Get financial statistics
     * 
     * @return Financial statistics including fines and room revenue
     */
    LibraryStatisticsDTO.FinancialStatistics getFinancialStatistics();

    /**
     * Get most active readers
     * 
     * @param limit Number of top readers to return
     * @return List of most active readers
     */
    List<LibraryStatisticsDTO.TopReaderDTO> getMostActiveReadersReport(Integer limit);

    /**
     * Get book category statistics
     * 
     * @return Statistics for each book category
     */
    List<LibraryStatisticsDTO.BookCategoryStats> getBookCategoryStatistics();
}