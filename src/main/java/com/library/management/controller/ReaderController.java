package com.library.management.controller;

import com.library.management.dto.request.ReaderRequestDTO;
import com.library.management.dto.response.ApiResponseDTO;
import com.library.management.dto.response.ReaderResponseDTO;
import com.library.management.service.ReaderService;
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
 * REST Controller for Reader management operations
 * 
 * @author Library Management Team
 * @version 1.0.0
 */
@RestController
@RequestMapping("/readers")
@RequiredArgsConstructor
@Tag(name = "Reader Management", description = "APIs for managing library readers/members")
public class ReaderController {

    private final ReaderService readerService;

    @Operation(
        summary = "Register a new reader",
        description = "Register a new library member. Email must be unique."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Reader registered successfully",
            content = @Content(schema = @Schema(implementation = ReaderResponseDTO.class))),
        @ApiResponse(responseCode = "400", description = "Invalid input data or email already exists")
    })
    @PostMapping
    public ResponseEntity<ApiResponseDTO<ReaderResponseDTO>> createReader(
            @Valid @RequestBody ReaderRequestDTO requestDTO) {
        ReaderResponseDTO createdReader = readerService.createReader(requestDTO);

        String raw = QueryCollector.drainAsString();
        String pretty = QueryJsonBuilder.build(raw);

        return ResponseEntity.status(HttpStatus.CREATED)
            .body(ApiResponseDTO.success(createdReader, "Reader registered successfully").withQuery(pretty));
    }

    @Operation(
        summary = "Update reader information",
        description = "Update reader personal information. Email must remain unique if changed."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Reader updated successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid input data or email already exists"),
        @ApiResponse(responseCode = "404", description = "Reader not found")
    })
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponseDTO<ReaderResponseDTO>> updateReader(
            @Parameter(description = "Reader ID", required = true) @PathVariable Integer id,
            @Valid @RequestBody ReaderRequestDTO requestDTO) {
        ReaderResponseDTO updatedReader = readerService.updateReader(id, requestDTO);

        String raw = QueryCollector.drainAsString();
        String pretty = QueryJsonBuilder.build(raw);

        return ResponseEntity.ok(ApiResponseDTO.success(updatedReader, "Reader updated successfully").withQuery(pretty));
    }

    @Operation(
        summary = "Get reader by ID",
        description = "Retrieve detailed information about a specific reader"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Reader found"),
        @ApiResponse(responseCode = "404", description = "Reader not found")
    })
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponseDTO<ReaderResponseDTO>> getReaderById(
            @Parameter(description = "Reader ID", required = true) @PathVariable Integer id) {
        ReaderResponseDTO reader = readerService.getReaderById(id);

        String raw = QueryCollector.drainAsString();
        String pretty = QueryJsonBuilder.build(raw);

        return ResponseEntity.ok(ApiResponseDTO.success(reader, "Reader retrieved successfully").withQuery(pretty));
    }

    @Operation(
        summary = "Get all readers",
        description = "Retrieve all registered readers with optional pagination"
    )
    @GetMapping
    public ResponseEntity<ApiResponseDTO<List<ReaderResponseDTO>>> getAllReaders(
            @Parameter(description = "Page number (0-based)") @RequestParam(required = false) Integer page,
            @Parameter(description = "Page size") @RequestParam(required = false) Integer size) {
        List<ReaderResponseDTO> readers = readerService.getAllReaders(page, size);

        String raw = QueryCollector.drainAsString();
        String pretty = QueryJsonBuilder.build(raw);

        return ResponseEntity.ok(ApiResponseDTO.success(readers, "Readers retrieved successfully").withQuery(pretty));
    }

    @Operation(
        summary = "Search readers by name",
        description = "Search for readers by name using case-insensitive partial matching"
    )
    @GetMapping("/search")
    public ResponseEntity<ApiResponseDTO<List<ReaderResponseDTO>>> searchReadersByName(
            @Parameter(description = "Name search term", required = true) @RequestParam String name) {
        List<ReaderResponseDTO> readers = readerService.searchReadersByName(name);

        String raw = QueryCollector.drainAsString();
        String pretty = QueryJsonBuilder.build(raw);

        return ResponseEntity.ok(ApiResponseDTO.success(readers, "Reader search completed successfully").withQuery(pretty));
    }

    @Operation(
        summary = "Get reader by email",
        description = "Find a reader by their email address"
    )
    @GetMapping("/email/{email}")
    public ResponseEntity<ApiResponseDTO<ReaderResponseDTO>> getReaderByEmail(
            @Parameter(description = "Reader email", required = true) @PathVariable String email) {
        ReaderResponseDTO reader = readerService.getReaderByEmail(email);

        String raw = QueryCollector.drainAsString();
        String pretty = QueryJsonBuilder.build(raw);

        return ResponseEntity.ok(ApiResponseDTO.success(reader, "Reader found by email").withQuery(pretty));
    }

    @Operation(
        summary = "Get readers with fines",
        description = "Retrieve all readers who have unpaid fines"
    )
    @GetMapping("/with-fines")
    public ResponseEntity<ApiResponseDTO<List<ReaderResponseDTO>>> getReadersWithFines() {
        List<ReaderResponseDTO> readers = readerService.getReadersWithFines();

        String raw = QueryCollector.drainAsString();
        String pretty = QueryJsonBuilder.build(raw);

        return ResponseEntity.ok(ApiResponseDTO.success(readers, "Readers with fines retrieved successfully").withQuery(pretty));
    }

    @Operation(
        summary = "Get readers with overdue books",
        description = "Retrieve all readers who have books that are currently overdue"
    )
    @GetMapping("/with-overdue-books")
    public ResponseEntity<ApiResponseDTO<List<ReaderResponseDTO>>> getReadersWithOverdueBooks() {
        List<ReaderResponseDTO> readers = readerService.getReadersWithOverdueBooks();

        String raw = QueryCollector.drainAsString();
        String pretty = QueryJsonBuilder.build(raw);

        return ResponseEntity.ok(ApiResponseDTO.success(readers, "Readers with overdue books retrieved successfully").withQuery(pretty));
    }

    @Operation(
        summary = "Get readers with active borrows",
        description = "Retrieve all readers who currently have borrowed books"
    )
    @GetMapping("/with-active-borrows")
    public ResponseEntity<ApiResponseDTO<List<ReaderResponseDTO>>> getReadersWithActiveBorrows() {
        List<ReaderResponseDTO> readers = readerService.getReadersWithActiveBorrows();

        String raw = QueryCollector.drainAsString();
        String pretty = QueryJsonBuilder.build(raw);

        return ResponseEntity.ok(ApiResponseDTO.success(readers, "Readers with active borrows retrieved successfully").withQuery(pretty));
    }

    @Operation(
        summary = "Get readers registered within date range",
        description = "Retrieve readers who registered within a specific date range"
    )
    @GetMapping("/registered-between")
    public ResponseEntity<ApiResponseDTO<List<ReaderResponseDTO>>> getReadersRegisteredBetween(
            @Parameter(description = "Start date (YYYY-MM-DD)", required = true)
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @Parameter(description = "End date (YYYY-MM-DD)", required = true)
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        List<ReaderResponseDTO> readers = readerService.getReadersRegisteredBetween(startDate, endDate);

        String raw = QueryCollector.drainAsString();
        String pretty = QueryJsonBuilder.build(raw);

        return ResponseEntity.ok(ApiResponseDTO.success(readers, "Readers registered in date range retrieved successfully").withQuery(pretty));
    }

    @Operation(
        summary = "Check if reader can borrow more books",
        description = "Check if a reader can borrow additional books (max 50 active borrows)"
    )
    @GetMapping("/{id}/can-borrow-more")
    public ResponseEntity<ApiResponseDTO<Boolean>> canReaderBorrowMore(
            @Parameter(description = "Reader ID", required = true) @PathVariable Integer id) {
        boolean canBorrow = readerService.canReaderBorrowMore(id);

        String raw = QueryCollector.drainAsString();
        String pretty = QueryJsonBuilder.build(raw);

        return ResponseEntity.ok(ApiResponseDTO.success(canBorrow, "Reader borrowing capacity checked").withQuery(pretty));
    }

    @Operation(
        summary = "Update reader fines",
        description = "Update the total fine amount for a reader (admin function)"
    )
    @PatchMapping("/{id}/fines")
    public ResponseEntity<ApiResponseDTO<ReaderResponseDTO>> updateReaderFines(
            @Parameter(description = "Reader ID", required = true) @PathVariable Integer id,
            @Parameter(description = "Total fine amount", required = true) @RequestParam Integer totalFines) {
        ReaderResponseDTO updatedReader = readerService.updateReaderFines(id, totalFines);

        String raw = QueryCollector.drainAsString();
        String pretty = QueryJsonBuilder.build(raw);

        return ResponseEntity.ok(ApiResponseDTO.success(updatedReader, "Reader fines updated successfully").withQuery(pretty));
    }

    @Operation(
        summary = "Get readers with most borrowed books",
        description = "Get readers ordered by number of books borrowed (most active readers)"
    )
    @GetMapping("/most-active")
    public ResponseEntity<ApiResponseDTO<List<Object[]>>> getReadersWithMostBorrows() {
        List<Object[]> readers = readerService.getReadersWithMostBorrows();

        String raw = QueryCollector.drainAsString();
        String pretty = QueryJsonBuilder.build(raw);

        return ResponseEntity.ok(ApiResponseDTO.success(readers, "Most active readers retrieved successfully").withQuery(pretty));
    }

    @Operation(
        summary = "Get readers ordered by fine amount",
        description = "Get readers ordered by total fine amount (highest fines first)"
    )
    @GetMapping("/ordered-by-fines")
    public ResponseEntity<ApiResponseDTO<List<Object[]>>> getReadersOrderedByFines() {
        List<Object[]> readers = readerService.getReadersOrderedByFines();

        String raw = QueryCollector.drainAsString();
        String pretty = QueryJsonBuilder.build(raw);

        return ResponseEntity.ok(ApiResponseDTO.success(readers, "Readers ordered by fines retrieved successfully").withQuery(pretty));
    }

    @Operation(
        summary = "Delete a reader",
        description = "Remove a reader from the system. Readers with active borrowed books cannot be deleted."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Reader deleted successfully"),
        @ApiResponse(responseCode = "400", description = "Reader cannot be deleted (has active borrows)"),
        @ApiResponse(responseCode = "404", description = "Reader not found")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponseDTO<Void>> deleteReader(
            @Parameter(description = "Reader ID", required = true) @PathVariable Integer id) {
        readerService.deleteReader(id);
        return ResponseEntity.ok(ApiResponseDTO.success("Reader deleted successfully"));
    }
}