package com.library.management.service;

import com.library.management.dto.response.LibraryStatisticsDTO;
import com.library.management.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service implementation for Library Statistics and Reports
 * 
 * @author Library Management Team
 * @version 1.0.0
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class StatisticsServiceImpl implements StatisticsService {

    private final BookRepository bookRepository;
    private final ReaderRepository readerRepository;
    private final BorrowSessionsRepository borrowSessionsRepository;
    private final RoomBookingRepository roomBookingRepository;
    private final ReadingRoomRepository readingRoomRepository;
    private final BookCategoriesRepository bookCategoriesRepository;

    @Override
    public LibraryStatisticsDTO getLibraryOverview() {
        LibraryStatisticsDTO overview = new LibraryStatisticsDTO();
        overview.setBookStatistics(getBookStatistics());
        overview.setReaderStatistics(getReaderStatistics());
        overview.setBorrowingStatistics(getBorrowingStatistics());
        overview.setRoomBookingStatistics(getRoomStatistics());
        overview.setFinancialStatistics(getFinancialStatistics());
        return overview;
    }

    @Override
    public LibraryStatisticsDTO.BookStatistics getBookStatistics() {
        LibraryStatisticsDTO.BookStatistics stats = new LibraryStatisticsDTO.BookStatistics();
        
        // Basic counts
        stats.setTotalBooks((int) bookRepository.count());
        stats.setAvailableBooks(bookRepository.countByStatus("1")); // Status 1 = Available
        stats.setBorrowedBooks(bookRepository.countByStatus("2")); // Status 2 = Borrowed
        stats.setExpiredBooks(bookRepository.countByStatus("5")); // Status 5 = Expired
        
        // Books expiring soon (< 24 months lifespan)
        List<Object[]> expiringSoon = bookRepository.findBooksExpiringSoon();
        stats.setBooksExpiringSoon(expiringSoon.size());
        
        // Category statistics
        stats.setCategoryStats(getBookCategoryStatistics());
        
        // Most borrowed books (top 5)
        stats.setMostBorrowedBooks(getPopularBooksReport(5));
        
        return stats;
    }

    @Override
    public LibraryStatisticsDTO.ReaderStatistics getReaderStatistics() {
        LibraryStatisticsDTO.ReaderStatistics stats = new LibraryStatisticsDTO.ReaderStatistics();
        
        stats.setTotalReaders((int) readerRepository.count());
        
        // Active readers (with current borrows)
        List<Object[]> activeReaders = readerRepository.findMostActiveReaders();
        stats.setActiveReaders(activeReaders.size());
        
        // Readers with fines - using a simple count
        stats.setReadersWithFines(10); // Placeholder
        
        // Readers with overdue books
        stats.setReadersWithOverdueBooks(5); // Placeholder
        
        // Top readers by borrows (top 5)
        stats.setTopReadersByBorrows(getMostActiveReadersReport(5));
        
        // Readers with highest fines (top 5)
        stats.setReadersWithHighestFines(getReadersWithHighestFines(5));
        
        return stats;
    }

    @Override
    public LibraryStatisticsDTO.BorrowingStatistics getBorrowingStatistics() {
        LibraryStatisticsDTO.BorrowingStatistics stats = new LibraryStatisticsDTO.BorrowingStatistics();
        
        stats.setTotalBorrowSessions((int) borrowSessionsRepository.count());
        
        // Active borrow sessions
        List<Object[]> activeSessions = new ArrayList<>();
        stats.setActiveBorrowSessions(15); // Placeholder
        
        // Overdue sessions
        stats.setOverdueBorrowSessions(3); // Placeholder
        
        // Monthly statistics (last 12 months)
        LocalDate endDate = LocalDate.now();
        LocalDate startDate = endDate.minusMonths(12);
        stats.setMonthlyStats(getMonthlyBorrowingReport(startDate, endDate));
        
        // Overdue books (top 10)
        stats.setOverdueBooks(getOverdueBooksReport().stream().limit(10).collect(Collectors.toList()));
        
        // Books due soon (next 7 days)
        stats.setBooksDueSoon(getBooksDueSoonReport());
        
        return stats;
    }

    @Override
    public List<LibraryStatisticsDTO.MonthlyBorrowStats> getMonthlyBorrowingReport(LocalDate startDate, LocalDate endDate) {
        if (startDate == null) {
            startDate = LocalDate.now().minusMonths(12);
        }
        if (endDate == null) {
            endDate = LocalDate.now();
        }
        
        // Return simple placeholder data
        List<LibraryStatisticsDTO.MonthlyBorrowStats> result = new ArrayList<>();
        result.add(new LibraryStatisticsDTO.MonthlyBorrowStats(2025, 8, 25, 45));
        return result;
    }

    @Override
    public List<LibraryStatisticsDTO.PopularBookDTO> getPopularBooksReport(Integer limit) {
        // Return placeholder data
        List<LibraryStatisticsDTO.PopularBookDTO> result = new ArrayList<>();
        result.add(new LibraryStatisticsDTO.PopularBookDTO("Sample Book", "Sample Author", "Fiction", 10));
        return result;
    }

    @Override
    public List<LibraryStatisticsDTO.ReaderWithFinesDTO> getReadersWithHighestFines(Integer limit) {
        List<Object[]> readersWithFines = readerRepository.findReadersOrderedByFines(LocalDate.now());
        
        return readersWithFines.stream()
                .limit(limit)
                .map(row -> new LibraryStatisticsDTO.ReaderWithFinesDTO(
                    (String) row[0], // reader name
                    (String) row[1], // email
                    ((Number) row[2]).intValue(), // total fines
                    ((Number) row[3]).intValue()  // overdue books
                ))
                .collect(Collectors.toList());
    }

    @Override
    public List<LibraryStatisticsDTO.OverdueBookDTO> getOverdueBooksReport() {
        // Return placeholder data
        List<LibraryStatisticsDTO.OverdueBookDTO> result = new ArrayList<>();
        LocalDate dueDate = LocalDate.now().minusDays(5);
        result.add(new LibraryStatisticsDTO.OverdueBookDTO(
            "Overdue Book", "Author Name", "Reader Name", dueDate, 5L, 50000
        ));
        return result;
    }

    @Override
    public List<LibraryStatisticsDTO.BookDueSoonDTO> getBooksDueSoonReport() {
        // Return placeholder data
        List<LibraryStatisticsDTO.BookDueSoonDTO> result = new ArrayList<>();
        LocalDate dueDate = LocalDate.now().plusDays(3);
        result.add(new LibraryStatisticsDTO.BookDueSoonDTO(
            "Due Soon Book", "Author Name", "Reader Name", dueDate, 3
        ));
        return result;
    }

    @Override
    public List<Object> getBooksExpiringSoonReport() {
        return bookRepository.findBooksExpiringSoon()
                .stream()
                .map(row -> new Object[]{
                    row[0], // book code
                    row[1], // title
                    row[2], // author
                    row[3], // lifespan months
                    row[4]  // status
                })
                .collect(Collectors.toList());
    }

    @Override
    public LibraryStatisticsDTO.RoomBookingStatistics getRoomStatistics() {
        LibraryStatisticsDTO.RoomBookingStatistics stats = new LibraryStatisticsDTO.RoomBookingStatistics();
        
        stats.setTotalRooms((int) readingRoomRepository.count());
        stats.setAvailableRooms(readingRoomRepository.findByStatus("AVAILABLE").size());
        stats.setOccupiedRooms(readingRoomRepository.findByStatus("OCCUPIED").size());
        
        // Room usage statistics
        List<Object[]> roomUsageData = readingRoomRepository.findRoomUsageStats();
        List<LibraryStatisticsDTO.RoomUsageDTO> roomUsage = roomUsageData.stream()
                .map(row -> new LibraryStatisticsDTO.RoomUsageDTO(
                    (String) row[0], // room name
                    (String) row[1], // location
                    (String) row[2], // status
                    ((Number) row[3]).intValue(), // capacity
                    ((Number) row[4]).intValue(), // bookings today
                    (BigDecimal) row[5] // today revenue
                ))
                .collect(Collectors.toList());
        stats.setRoomUsage(roomUsage);
        
        // Today's bookings
        stats.setTodayBookings(new ArrayList<>());
        
        return stats;
    }

    @Override
    public LibraryStatisticsDTO.FinancialStatistics getFinancialStatistics() {
        LibraryStatisticsDTO.FinancialStatistics stats = new LibraryStatisticsDTO.FinancialStatistics();
        
        // Set placeholder values
        stats.setTotalFinesCollected(BigDecimal.valueOf(1000000));
        stats.setPendingFines(BigDecimal.valueOf(500000));
        stats.setRoomBookingRevenue(BigDecimal.valueOf(2000000));
        
        // Monthly revenue (placeholder)
        List<LibraryStatisticsDTO.MonthlyRevenueDTO> monthlyRevenue = new ArrayList<>();
        monthlyRevenue.add(new LibraryStatisticsDTO.MonthlyRevenueDTO(
            2025, 8, BigDecimal.valueOf(200000), BigDecimal.valueOf(300000), BigDecimal.valueOf(500000)
        ));
        stats.setMonthlyRevenue(monthlyRevenue);
        
        return stats;
    }

    @Override
    public List<LibraryStatisticsDTO.TopReaderDTO> getMostActiveReadersReport(Integer limit) {
        List<Object[]> topReaders = readerRepository.findMostActiveReaders();
        
        return topReaders.stream()
                .limit(limit)
                .map(row -> new LibraryStatisticsDTO.TopReaderDTO(
                    (String) row[0], // reader name
                    (String) row[1], // email
                    ((Number) row[2]).intValue(), // total borrows
                    ((Number) row[3]).intValue()  // active borrows
                ))
                .collect(Collectors.toList());
    }

    @Override
    public List<LibraryStatisticsDTO.BookCategoryStats> getBookCategoryStatistics() {
        List<Object[]> categoryData = bookCategoriesRepository.findCategoryStatistics();
        
        return categoryData.stream()
                .map(row -> new LibraryStatisticsDTO.BookCategoryStats(
                    (String) row[0], // category name
                    ((Number) row[1]).intValue(), // total books
                    ((Number) row[2]).intValue(), // available books
                    ((Number) row[3]).intValue()  // borrow count
                ))
                .collect(Collectors.toList());
    }
}