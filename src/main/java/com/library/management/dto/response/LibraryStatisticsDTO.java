package com.library.management.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * DTO for Library Statistics and Reports
 * 
 * @author Library Management Team
 * @version 1.0.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class LibraryStatisticsDTO {

    // Book Statistics
    private BookStatistics bookStatistics;
    
    // Reader Statistics
    private ReaderStatistics readerStatistics;
    
    // Borrowing Statistics
    private BorrowingStatistics borrowingStatistics;
    
    // Room Booking Statistics
    private RoomBookingStatistics roomBookingStatistics;
    
    // Financial Statistics
    private FinancialStatistics financialStatistics;

    /**
     * Book-related statistics
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class BookStatistics {
        private Integer totalBooks;
        private Integer availableBooks;
        private Integer borrowedBooks;
        private Integer expiredBooks;
        private Integer booksExpiringSoon; // < 24 months
        private List<BookCategoryStats> categoryStats;
        private List<PopularBookDTO> mostBorrowedBooks;
    }

    /**
     * Reader-related statistics
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ReaderStatistics {
        private Integer totalReaders;
        private Integer activeReaders; // with current borrows
        private Integer readersWithFines;
        private Integer readersWithOverdueBooks;
        private List<TopReaderDTO> topReadersByBorrows;
        private List<ReaderWithFinesDTO> readersWithHighestFines;
    }

    /**
     * Borrowing-related statistics
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class BorrowingStatistics {
        private Integer totalBorrowSessions;
        private Integer activeBorrowSessions;
        private Integer overdueBorrowSessions;
        private List<MonthlyBorrowStats> monthlyStats;
        private List<OverdueBookDTO> overdueBooks;
        private List<BookDueSoonDTO> booksDueSoon;
    }

    /**
     * Room booking statistics
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RoomBookingStatistics {
        private Integer totalRooms;
        private Integer availableRooms;
        private Integer occupiedRooms;
        private List<RoomUsageDTO> roomUsage;
        private List<RoomBookingResponseDTO> todayBookings;
    }

    /**
     * Financial statistics
     */
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class FinancialStatistics {
        private BigDecimal totalFinesCollected;
        private BigDecimal pendingFines;
        private BigDecimal roomBookingRevenue;
        private List<MonthlyRevenueDTO> monthlyRevenue;
    }

    // Support DTOs
    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class BookCategoryStats {
        private String categoryName;
        private Integer totalBooks;
        private Integer availableBooks;
        private Integer borrowCount;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PopularBookDTO {
        private String title;
        private String authorName;
        private String categoryName;
        private Integer borrowCount;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TopReaderDTO {
        private String readerName;
        private String email;
        private Integer totalBorrows;
        private Integer activeBorrows;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ReaderWithFinesDTO {
        private String readerName;
        private String email;
        private Integer totalFines;
        private Integer overdueBooks;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class MonthlyBorrowStats {
        private Integer year;
        private Integer month;
        private Integer borrowCount;
        private Integer booksCount;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class OverdueBookDTO {
        private String bookTitle;
        private String authorName;
        private String readerName;
        private LocalDate dueDate;
        private Long daysOverdue;
        private Integer fineAmount;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class BookDueSoonDTO {
        private String bookTitle;
        private String authorName;
        private String readerName;
        private LocalDate dueDate;
        private Integer daysUntilDue;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class RoomUsageDTO {
        private String roomName;
        private String location;
        private String status;
        private Integer capacity;
        private Integer bookingsToday;
        private BigDecimal todayRevenue;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class MonthlyRevenueDTO {
        private Integer year;
        private Integer month;
        private BigDecimal fineRevenue;
        private BigDecimal roomRevenue;
        private BigDecimal totalRevenue;
    }
}