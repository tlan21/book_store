package com.library.management.controller;

import com.library.management.dto.response.ApiResponseDTO;
import com.library.management.dto.response.LibraryStatisticsDTO;
import com.library.management.service.StatisticsService;
import com.library.management.sql.QueryCollector;
import com.library.management.sql.QueryJsonBuilder;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

/**
 * REST Controller for Library Statistics and Reports
 * 
 * @author Library Management Team
 * @version 1.0.0
 */
@RestController
@RequestMapping("/statistics")
@RequiredArgsConstructor
@Tag(name = "Statistics & Reports", description = "APIs for library statistics, reports and analytics")
public class StatisticsController {

    private final StatisticsService statisticsService;

    @Operation(
        summary = "Get comprehensive library statistics",
        description = "Retrieve complete statistics including books, readers, borrowing, and financial data"
    )
    @GetMapping("/overview")
    public ResponseEntity<ApiResponseDTO<LibraryStatisticsDTO>> getLibraryOverview() {
        LibraryStatisticsDTO statistics = statisticsService.getLibraryOverview();

        String raw = QueryCollector.drainAsString();
        String pretty = QueryJsonBuilder.build(raw);

        return ResponseEntity.ok(ApiResponseDTO.success(statistics, "Library statistics retrieved successfully").withQuery(pretty));
    }

    @Operation(
        summary = "Get book statistics",
        description = "Retrieve statistics about books: total, available, borrowed, expired, and expiring soon"
    )
    @GetMapping("/books")
    public ResponseEntity<ApiResponseDTO<LibraryStatisticsDTO.BookStatistics>> getBookStatistics() {
        LibraryStatisticsDTO.BookStatistics statistics = statisticsService.getBookStatistics();

        String raw = QueryCollector.drainAsString();
        String pretty = QueryJsonBuilder.build(raw);

        return ResponseEntity.ok(ApiResponseDTO.success(statistics, "Book statistics retrieved successfully").withQuery(pretty));
    }

    @Operation(
        summary = "Get reader statistics",
        description = "Retrieve statistics about readers: total, active, with fines, and with overdue books"
    )
    @GetMapping("/readers")
    public ResponseEntity<ApiResponseDTO<LibraryStatisticsDTO.ReaderStatistics>> getReaderStatistics() {
        LibraryStatisticsDTO.ReaderStatistics statistics = statisticsService.getReaderStatistics();

        String raw = QueryCollector.drainAsString();
        String pretty = QueryJsonBuilder.build(raw);

        return ResponseEntity.ok(ApiResponseDTO.success(statistics, "Reader statistics retrieved successfully").withQuery(pretty));
    }

    @Operation(
        summary = "Get borrowing statistics",
        description = "Retrieve borrowing statistics: total sessions, active, overdue, and monthly trends"
    )
    @GetMapping("/borrowing")
    public ResponseEntity<ApiResponseDTO<LibraryStatisticsDTO.BorrowingStatistics>> getBorrowingStatistics() {
        LibraryStatisticsDTO.BorrowingStatistics statistics = statisticsService.getBorrowingStatistics();

        String raw = QueryCollector.drainAsString();
        String pretty = QueryJsonBuilder.build(raw);

        return ResponseEntity.ok(ApiResponseDTO.success(statistics, "Borrowing statistics retrieved successfully").withQuery(pretty));
    }

    @Operation(
        summary = "Get monthly borrowing report",
        description = "Get borrowing statistics grouped by month for trend analysis"
    )
    @GetMapping("/borrowing/monthly")
    public ResponseEntity<ApiResponseDTO<List<LibraryStatisticsDTO.MonthlyBorrowStats>>> getMonthlyBorrowingReport(
            @Parameter(description = "Start date (YYYY-MM-DD)")
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @Parameter(description = "End date (YYYY-MM-DD)")
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        List<LibraryStatisticsDTO.MonthlyBorrowStats> report = statisticsService.getMonthlyBorrowingReport(startDate, endDate);

        String raw = QueryCollector.drainAsString();
        String pretty = QueryJsonBuilder.build(raw);

        return ResponseEntity.ok(ApiResponseDTO.success(report, "Monthly borrowing report generated successfully").withQuery(pretty));
    }

    @Operation(
        summary = "Get popular books report",
        description = "Get books ordered by borrow count (most popular first)"
    )
    @GetMapping("/books/popular")
    public ResponseEntity<ApiResponseDTO<List<LibraryStatisticsDTO.PopularBookDTO>>> getPopularBooksReport(
            @Parameter(description = "Number of top books to return") @RequestParam(defaultValue = "10") Integer limit) {
        List<LibraryStatisticsDTO.PopularBookDTO> report = statisticsService.getPopularBooksReport(limit);

        String raw = QueryCollector.drainAsString();
        String pretty = QueryJsonBuilder.build(raw);

        return ResponseEntity.ok(ApiResponseDTO.success(report, "Popular books report generated successfully").withQuery(pretty));
    }

    @Operation(
        summary = "Get readers with highest fines",
        description = "Get readers ordered by total fine amount with number of overdue books"
    )
    @GetMapping("/readers/highest-fines")
    public ResponseEntity<ApiResponseDTO<List<LibraryStatisticsDTO.ReaderWithFinesDTO>>> getReadersWithHighestFines(
            @Parameter(description = "Number of top readers to return") @RequestParam(defaultValue = "10") Integer limit) {
        List<LibraryStatisticsDTO.ReaderWithFinesDTO> report = statisticsService.getReadersWithHighestFines(limit);

        String raw = QueryCollector.drainAsString();
        String pretty = QueryJsonBuilder.build(raw);

        return ResponseEntity.ok(ApiResponseDTO.success(report, "Readers with highest fines report generated successfully").withQuery(pretty));
    }

    @Operation(
        summary = "Get overdue books report",
        description = "Get all overdue books ordered by days overdue (highest first)"
    )
    @GetMapping("/books/overdue")
    public ResponseEntity<ApiResponseDTO<List<LibraryStatisticsDTO.OverdueBookDTO>>> getOverdueBooksReport() {
        List<LibraryStatisticsDTO.OverdueBookDTO> report = statisticsService.getOverdueBooksReport();

        String raw = QueryCollector.drainAsString();
        String pretty = QueryJsonBuilder.build(raw);

        return ResponseEntity.ok(ApiResponseDTO.success(report, "Overdue books report generated successfully").withQuery(pretty));
    }

    @Operation(
        summary = "Get books due soon report",
        description = "Get books that are due within the next 7 days"
    )
    @GetMapping("/books/due-soon")
    public ResponseEntity<ApiResponseDTO<List<LibraryStatisticsDTO.BookDueSoonDTO>>> getBooksDueSoonReport() {
        List<LibraryStatisticsDTO.BookDueSoonDTO> report = statisticsService.getBooksDueSoonReport();

        String raw = QueryCollector.drainAsString();
        String pretty = QueryJsonBuilder.build(raw);

        return ResponseEntity.ok(ApiResponseDTO.success(report, "Books due soon report generated successfully").withQuery(pretty));
    }

    @Operation(
        summary = "Get books expiring soon report",
        description = "Get books with lifespan less than 24 months (2 years)"
    )
    @GetMapping("/books/expiring-soon")
    public ResponseEntity<ApiResponseDTO<List<Object>>> getBooksExpiringSoonReport() {
        List<Object> report = statisticsService.getBooksExpiringSoonReport();

        String raw = QueryCollector.drainAsString();
        String pretty = QueryJsonBuilder.build(raw);

        return ResponseEntity.ok(ApiResponseDTO.success(report, "Books expiring soon report generated successfully").withQuery(pretty));
    }

    @Operation(
        summary = "Get room usage statistics",
        description = "Get statistics about reading room usage including bookings and revenue"
    )
    @GetMapping("/rooms")
    public ResponseEntity<ApiResponseDTO<LibraryStatisticsDTO.RoomBookingStatistics>> getRoomStatistics() {
        LibraryStatisticsDTO.RoomBookingStatistics statistics = statisticsService.getRoomStatistics();

        String raw = QueryCollector.drainAsString();
        String pretty = QueryJsonBuilder.build(raw);

        return ResponseEntity.ok(ApiResponseDTO.success(statistics, "Room statistics retrieved successfully").withQuery(pretty));
    }

    @Operation(
        summary = "Get financial statistics",
        description = "Get financial statistics including fines collected and room booking revenue"
    )
    @GetMapping("/financial")
    public ResponseEntity<ApiResponseDTO<LibraryStatisticsDTO.FinancialStatistics>> getFinancialStatistics() {
        LibraryStatisticsDTO.FinancialStatistics statistics = statisticsService.getFinancialStatistics();

        String raw = QueryCollector.drainAsString();
        String pretty = QueryJsonBuilder.build(raw);

        return ResponseEntity.ok(ApiResponseDTO.success(statistics, "Financial statistics retrieved successfully").withQuery(pretty));
    }

    @Operation(
        summary = "Get most active readers",
        description = "Get readers ordered by number of books borrowed (most active first)"
    )
    @GetMapping("/readers/most-active")
    public ResponseEntity<ApiResponseDTO<List<LibraryStatisticsDTO.TopReaderDTO>>> getMostActiveReadersReport(
            @Parameter(description = "Number of top readers to return") @RequestParam(defaultValue = "10") Integer limit) {
        List<LibraryStatisticsDTO.TopReaderDTO> report = statisticsService.getMostActiveReadersReport(limit);

        String raw = QueryCollector.drainAsString();
        String pretty = QueryJsonBuilder.build(raw);

        return ResponseEntity.ok(ApiResponseDTO.success(report, "Most active readers report generated successfully").withQuery(pretty));
    }

    @Operation(
        summary = "Get book category statistics",
        description = "Get statistics for each book category including total books and borrow count"
    )
    @GetMapping("/books/by-category")
    public ResponseEntity<ApiResponseDTO<List<LibraryStatisticsDTO.BookCategoryStats>>> getBookCategoryStatistics() {
        List<LibraryStatisticsDTO.BookCategoryStats> statistics = statisticsService.getBookCategoryStatistics();

        String raw = QueryCollector.drainAsString();
        String pretty = QueryJsonBuilder.build(raw);

        return ResponseEntity.ok(ApiResponseDTO.success(statistics, "Book category statistics retrieved successfully").withQuery(pretty));
    }
}