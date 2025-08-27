package com.library.management.controller;

import com.library.management.dto.request.BorrowRequestDTO;
import com.library.management.dto.request.ReturnBookRequestDTO;
import com.library.management.dto.response.ApiResponseDTO;
import com.library.management.dto.response.BorrowSessionResponseDTO;
import com.library.management.service.BorrowService;
import com.library.management.sql.QueryCollector;
import com.library.management.sql.QueryJsonBuilder;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

/**
 * REST Controller for Book Borrowing and Returning operations
 * 
 * @author Library Management Team
 * @version 1.0.0
 */
@RestController
@RequestMapping("/borrow")
@RequiredArgsConstructor
@Tag(name = "Book Borrowing", description = "APIs for borrowing and returning books")
public class BorrowController {

    private final BorrowService borrowService;

    @Operation(
        summary = "Borrow books",
        description = "Create a new borrowing session. Maximum 10 books per session, maximum 50 books per reader at any time."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Books borrowed successfully",
            content = @Content(schema = @Schema(implementation = BorrowSessionResponseDTO.class))),
        @ApiResponse(responseCode = "400", description = "Invalid request or borrowing limits exceeded"),
        @ApiResponse(responseCode = "404", description = "Reader, librarian, or book not found")
    })
    @PostMapping
    public ResponseEntity<ApiResponseDTO<BorrowSessionResponseDTO>> borrowBooks(
            @Valid @RequestBody BorrowRequestDTO requestDTO) {
        BorrowSessionResponseDTO borrowSession = borrowService.borrowBooks(requestDTO);

        String raw = QueryCollector.drainAsString();
        String pretty = QueryJsonBuilder.build(raw);

        return ResponseEntity.status(HttpStatus.CREATED)
            .body(ApiResponseDTO.success(borrowSession, "Books borrowed successfully").withQuery(pretty));
    }

    @Operation(
        summary = "Return books",
        description = "Return borrowed books and calculate late fees if applicable. " +
                     "Late fees are calculated based on book category and number of days overdue."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Books returned successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid request or books already returned"),
        @ApiResponse(responseCode = "404", description = "Borrow session or book not found")
    })
    @PostMapping("/return")
    public ResponseEntity<ApiResponseDTO<BorrowSessionResponseDTO>> returnBooks(
            @Valid @RequestBody ReturnBookRequestDTO requestDTO) {
        BorrowSessionResponseDTO borrowSession = borrowService.returnBooks(requestDTO);

        String raw = QueryCollector.drainAsString();
        String pretty = QueryJsonBuilder.build(raw);

        return ResponseEntity.ok(ApiResponseDTO.success(borrowSession, "Books returned successfully").withQuery(pretty));
    }

    @Operation(
        summary = "Get borrow session by ID",
        description = "Retrieve detailed information about a specific borrowing session"
    )
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponseDTO<BorrowSessionResponseDTO>> getBorrowSessionById(
            @Parameter(description = "Borrow session ID", required = true) @PathVariable Integer id) {
        BorrowSessionResponseDTO borrowSession = borrowService.getBorrowSessionById(id);

        String raw = QueryCollector.drainAsString();
        String pretty = QueryJsonBuilder.build(raw);

        return ResponseEntity.ok(ApiResponseDTO.success(borrowSession, "Borrow session retrieved successfully").withQuery(pretty));
    }

    @Operation(
        summary = "Get borrow sessions by reader",
        description = "Retrieve all borrowing sessions for a specific reader"
    )
    @GetMapping("/reader/{readerId}")
    public ResponseEntity<ApiResponseDTO<List<BorrowSessionResponseDTO>>> getBorrowSessionsByReader(
            @Parameter(description = "Reader ID", required = true) @PathVariable Integer readerId) {
        List<BorrowSessionResponseDTO> sessions = borrowService.getBorrowSessionsByReader(readerId);

        String raw = QueryCollector.drainAsString();
        String pretty = QueryJsonBuilder.build(raw);

        return ResponseEntity.ok(ApiResponseDTO.success(sessions, "Reader borrow sessions retrieved successfully").withQuery(pretty));
    }

    @Operation(
        summary = "Get active borrow sessions",
        description = "Retrieve all currently active borrowing sessions (books not yet returned)"
    )
    @GetMapping("/active")
    public ResponseEntity<ApiResponseDTO<List<BorrowSessionResponseDTO>>> getActiveBorrowSessions() {
        List<BorrowSessionResponseDTO> sessions = borrowService.getActiveBorrowSessions();

        String raw = QueryCollector.drainAsString();
        String pretty = QueryJsonBuilder.build(raw);

        return ResponseEntity.ok(ApiResponseDTO.success(sessions, "Active borrow sessions retrieved successfully").withQuery(pretty));
    }

    @Operation(
        summary = "Get overdue borrow sessions",
        description = "Retrieve all borrowing sessions with overdue books"
    )
    @GetMapping("/overdue")
    public ResponseEntity<ApiResponseDTO<List<BorrowSessionResponseDTO>>> getOverdueBorrowSessions() {
        List<BorrowSessionResponseDTO> sessions = borrowService.getOverdueBorrowSessions();

        String raw = QueryCollector.drainAsString();
        String pretty = QueryJsonBuilder.build(raw);

        return ResponseEntity.ok(ApiResponseDTO.success(sessions, "Overdue borrow sessions retrieved successfully").withQuery(pretty));
    }

    @Operation(
        summary = "Get borrow sessions within date range",
        description = "Retrieve borrowing sessions within a specified date range"
    )
    @GetMapping("/date-range")
    public ResponseEntity<ApiResponseDTO<List<BorrowSessionResponseDTO>>> getBorrowSessionsBetween(
            @Parameter(description = "Start date (YYYY-MM-DD)", required = true)
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @Parameter(description = "End date (YYYY-MM-DD)", required = true)
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        List<BorrowSessionResponseDTO> sessions = borrowService.getBorrowSessionsBetween(startDate, endDate);

        String raw = QueryCollector.drainAsString();
        String pretty = QueryJsonBuilder.build(raw);

        return ResponseEntity.ok(ApiResponseDTO.success(sessions, "Borrow sessions retrieved successfully").withQuery(pretty));
    }

    @Operation(
        summary = "Get currently borrowed books",
        description = "Retrieve all books that are currently borrowed, ordered by due date"
    )
    @GetMapping("/current-books")
    public ResponseEntity<ApiResponseDTO<List<BorrowSessionResponseDTO.BookBorrowDetailDTO>>> getCurrentlyBorrowedBooks() {
        List<BorrowSessionResponseDTO.BookBorrowDetailDTO> books = borrowService.getCurrentlyBorrowedBooks();

        String raw = QueryCollector.drainAsString();
        String pretty = QueryJsonBuilder.build(raw);

        return ResponseEntity.ok(ApiResponseDTO.success(books, "Currently borrowed books retrieved successfully").withQuery(pretty));
    }

    @Operation(
        summary = "Get overdue books",
        description = "Retrieve all overdue books ordered by number of days overdue (highest first)"
    )
    @GetMapping("/overdue-books")
    public ResponseEntity<ApiResponseDTO<List<BorrowSessionResponseDTO.BookBorrowDetailDTO>>> getOverdueBooks() {
        List<BorrowSessionResponseDTO.BookBorrowDetailDTO> books = borrowService.getOverdueBooks();

        String raw = QueryCollector.drainAsString();
        String pretty = QueryJsonBuilder.build(raw);

        return ResponseEntity.ok(ApiResponseDTO.success(books, "Overdue books retrieved successfully").withQuery(pretty));
    }

    @Operation(
        summary = "Get books due soon",
        description = "Retrieve books that are due within the next 7 days"
    )
    @GetMapping("/due-soon")
    public ResponseEntity<ApiResponseDTO<List<BorrowSessionResponseDTO.BookBorrowDetailDTO>>> getBooksDueSoon() {
        List<BorrowSessionResponseDTO.BookBorrowDetailDTO> books = borrowService.getBooksDueSoon();

        String raw = QueryCollector.drainAsString();
        String pretty = QueryJsonBuilder.build(raw);

        return ResponseEntity.ok(ApiResponseDTO.success(books, "Books due soon retrieved successfully").withQuery(pretty));
    }

    @Operation(
        summary = "Check reader borrowing capacity",
        description = "Check if a reader can borrow more books (max 50 total active borrows)"
    )
    @GetMapping("/reader/{readerId}/can-borrow")
    public ResponseEntity<ApiResponseDTO<Boolean>> canReaderBorrowBooks(
            @Parameter(description = "Reader ID", required = true) @PathVariable Integer readerId,
            @Parameter(description = "Number of books to borrow", required = true) @RequestParam Integer bookCount) {
        boolean canBorrow = borrowService.canReaderBorrowBooks(readerId, bookCount);

        String raw = QueryCollector.drainAsString();
        String pretty = QueryJsonBuilder.build(raw);

        return ResponseEntity.ok(ApiResponseDTO.success(canBorrow, "Reader borrowing capacity checked").withQuery(pretty));
    }

    @Operation(
        summary = "Get reader's active borrowed book count",
        description = "Get the number of books currently borrowed by a reader"
    )
    @GetMapping("/reader/{readerId}/active-count")
    public ResponseEntity<ApiResponseDTO<Integer>> getActiveBorrowedBookCount(
            @Parameter(description = "Reader ID", required = true) @PathVariable Integer readerId) {
        Integer count = borrowService.getActiveBorrowedBookCount(readerId);

        String raw = QueryCollector.drainAsString();
        String pretty = QueryJsonBuilder.build(raw);

        return ResponseEntity.ok(ApiResponseDTO.success(count, "Active borrowed book count retrieved").withQuery(pretty));
    }

    @Operation(
        summary = "Get readers with overdue books",
        description = "Get readers who have overdue books, ordered by total fine amount and number of overdue books"
    )
    @GetMapping("/readers-with-overdue")
    public ResponseEntity<ApiResponseDTO<List<Object[]>>> getReadersWithOverdueBooks() {
        List<Object[]> readers = borrowService.getReadersWithOverdueBooks();

        String raw = QueryCollector.drainAsString();
        String pretty = QueryJsonBuilder.build(raw);

        return ResponseEntity.ok(ApiResponseDTO.success(readers, "Readers with overdue books retrieved successfully").withQuery(pretty));
    }

    @Operation(
        summary = "Get most borrowed book titles",
        description = "Get book titles ordered by borrow count (most borrowed first)"
    )
    @GetMapping("/most-borrowed-titles")
    public ResponseEntity<ApiResponseDTO<List<Object[]>>> getMostBorrowedBookTitles() {
        List<Object[]> titles = borrowService.getMostBorrowedBookTitles();

        String raw = QueryCollector.drainAsString();
        String pretty = QueryJsonBuilder.build(raw);

        return ResponseEntity.ok(ApiResponseDTO.success(titles, "Most borrowed book titles retrieved successfully").withQuery(pretty));
    }

    @Operation(
        summary = "Calculate late fee",
        description = "Calculate the late fee for a book based on its category and days overdue"
    )
    @GetMapping("/calculate-fee")
    public ResponseEntity<ApiResponseDTO<Integer>> calculateLateFee(
            @Parameter(description = "Book title ID", required = true) @RequestParam Integer bookTitleId,
            @Parameter(description = "Number of days overdue", required = true) @RequestParam Integer daysOverdue) {
        Integer lateFee = borrowService.calculateLateFee(bookTitleId, daysOverdue);

        String raw = QueryCollector.drainAsString();
        String pretty = QueryJsonBuilder.build(raw);

        return ResponseEntity.ok(ApiResponseDTO.success(lateFee, "Late fee calculated successfully").withQuery(pretty));
    }

    @Operation(
        summary = "Extend due date",
        description = "Extend the due date for a borrowing session (admin function)"
    )
    @PatchMapping("/{sessionId}/extend-due-date")
    public ResponseEntity<ApiResponseDTO<BorrowSessionResponseDTO>> extendDueDate(
            @Parameter(description = "Borrow session ID", required = true) @PathVariable Integer sessionId,
            @Parameter(description = "New due date (YYYY-MM-DD)", required = true)
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate newDueDate) {
        BorrowSessionResponseDTO session = borrowService.extendDueDate(sessionId, newDueDate);

        String raw = QueryCollector.drainAsString();
        String pretty = QueryJsonBuilder.build(raw);

        return ResponseEntity.ok(ApiResponseDTO.success(session, "Due date extended successfully").withQuery(pretty));
    }
}