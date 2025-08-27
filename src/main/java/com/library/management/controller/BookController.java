package com.library.management.controller;

import com.library.management.dto.request.BookRequestDTO;
import com.library.management.dto.response.ApiResponseDTO;
import com.library.management.dto.response.BookResponseDTO;
import com.library.management.service.BookService;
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
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST Controller for Book management operations
 * 
 * @author Library Management Team
 * @version 1.0.0
 */
@RestController
@RequestMapping("/books")
@RequiredArgsConstructor
@Tag(name = "Book Management", description = "APIs for managing books in the library system")
public class BookController {

    private final BookService bookService;

    @Operation(
        summary = "Create a new book",
        description = "Add a new book copy to the library system. Each book must be associated with an existing book title."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "201", description = "Book created successfully",
            content = @Content(schema = @Schema(implementation = BookResponseDTO.class))),
        @ApiResponse(responseCode = "400", description = "Invalid input data"),
        @ApiResponse(responseCode = "404", description = "Book title not found")
    })
    @PostMapping
    public ResponseEntity<ApiResponseDTO<BookResponseDTO>> createBook(
            @Valid @RequestBody BookRequestDTO requestDTO) {
        BookResponseDTO createdBook = bookService.createBook(requestDTO);
        String raw = QueryCollector.drainAsString();
        String pretty = QueryJsonBuilder.build(raw);

        return ResponseEntity.status(HttpStatus.CREATED)
            .body(ApiResponseDTO.success(createdBook, "Book created successfully").withQuery(pretty));
    }

    @Operation(
        summary = "Update an existing book",
        description = "Update book information including code, status, and lifespan"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Book updated successfully"),
        @ApiResponse(responseCode = "400", description = "Invalid input data"),
        @ApiResponse(responseCode = "404", description = "Book not found")
    })
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponseDTO<BookResponseDTO>> updateBook(
            @Parameter(description = "Book ID", required = true) @PathVariable Integer id,
            @Valid @RequestBody BookRequestDTO requestDTO) {
        BookResponseDTO updatedBook = bookService.updateBook(id, requestDTO);

        String raw = QueryCollector.drainAsString();
        String pretty = QueryJsonBuilder.build(raw);

        return ResponseEntity.ok(ApiResponseDTO.success(updatedBook, "Book updated successfully").withQuery(pretty));
    }

    @Operation(
        summary = "Get book by ID",
        description = "Retrieve detailed information about a specific book"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Book found"),
        @ApiResponse(responseCode = "404", description = "Book not found")
    })
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponseDTO<BookResponseDTO>> getBookById(
            @Parameter(description = "Book ID", required = true) @PathVariable Integer id) {
        BookResponseDTO book = bookService.getBookById(id);

        String raw = QueryCollector.drainAsString();
        String pretty = QueryJsonBuilder.build(raw);

        return ResponseEntity.ok(ApiResponseDTO.success(book, "Book retrieved successfully").withQuery(pretty));
    }

    @Operation(
        summary = "Get all books",
        description = "Retrieve all books with optional pagination and filtering by status, category, or author"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Books retrieved successfully")
    })
    @GetMapping
    public ResponseEntity<ApiResponseDTO<List<BookResponseDTO>>> getAllBooks(
            @Parameter(description = "Page number (0-based)") @RequestParam(required = false) Integer page,
            @Parameter(description = "Page size") @RequestParam(required = false) Integer size,
            @Parameter(description = "Filter by book status (1=Available, 2=Borrowed, 3=Damaged, 4=Lost, 5=Expired)") 
            @RequestParam(required = false) String status,
            @Parameter(description = "Filter by category name") @RequestParam(required = false) String category,
            @Parameter(description = "Filter by author name") @RequestParam(required = false) String author) {
        List<BookResponseDTO> books = bookService.getAllBooks(page, size, status, category, author);

        String raw = QueryCollector.drainAsString();
        String pretty = QueryJsonBuilder.build(raw);

        return ResponseEntity.ok(ApiResponseDTO.success(books, "Books retrieved successfully").withQuery(pretty));
    }

    @Operation(
        summary = "Get available books",
        description = "Retrieve all books that are currently available for borrowing"
    )
    @GetMapping("/available")
    public ResponseEntity<ApiResponseDTO<List<BookResponseDTO>>> getAvailableBooks() {
        List<BookResponseDTO> books = bookService.getAvailableBooks();

        String raw = QueryCollector.drainAsString();
        String pretty = QueryJsonBuilder.build(raw);

        return ResponseEntity.ok(ApiResponseDTO.success(books, "Available books retrieved successfully").withQuery(pretty));
    }

    @Operation(
        summary = "Get borrowed books",
        description = "Retrieve all books that are currently borrowed"
    )
    @GetMapping("/borrowed")
    public ResponseEntity<ApiResponseDTO<List<BookResponseDTO>>> getBorrowedBooks() {
        List<BookResponseDTO> books = bookService.getBorrowedBooks();

        String raw = QueryCollector.drainAsString();
        String pretty = QueryJsonBuilder.build(raw);

        return ResponseEntity.ok(ApiResponseDTO.success(books, "Borrowed books retrieved successfully").withQuery(pretty));
    }

    @Operation(
        summary = "Get books expiring soon",
        description = "Retrieve books with lifespan less than 24 months (2 years)"
    )
    @GetMapping("/expiring-soon")
    public ResponseEntity<ApiResponseDTO<List<BookResponseDTO>>> getBooksExpiringSoon() {
        List<BookResponseDTO> books = bookService.getBooksExpiringSoon();

        String raw = QueryCollector.drainAsString();
        String pretty = QueryJsonBuilder.build(raw);

        return ResponseEntity.ok(ApiResponseDTO.success(books, "Books expiring soon retrieved successfully").withQuery(pretty));
    }

    @Operation(
        summary = "Search books by title",
        description = "Search for books by title using case-insensitive partial matching"
    )
    @GetMapping("/search")
    public ResponseEntity<ApiResponseDTO<List<BookResponseDTO>>> searchBooksByTitle(
            @Parameter(description = "Title search term", required = true) @RequestParam String title) {
        List<BookResponseDTO> books = bookService.searchBooksByTitle(title);

        String raw = QueryCollector.drainAsString();
        String pretty = QueryJsonBuilder.build(raw);

        return ResponseEntity.ok(ApiResponseDTO.success(books, "Books search completed successfully").withQuery(pretty));
    }

    @Operation(
        summary = "Get books by category",
        description = "Retrieve all books belonging to a specific category"
    )
    @GetMapping("/category/{categoryName}")
    public ResponseEntity<ApiResponseDTO<List<BookResponseDTO>>> getBooksByCategory(
            @Parameter(description = "Category name", required = true) @PathVariable String categoryName) {
        List<BookResponseDTO> books = bookService.getBooksByCategory(categoryName);

        String raw = QueryCollector.drainAsString();
        String pretty = QueryJsonBuilder.build(raw);

        return ResponseEntity.ok(ApiResponseDTO.success(books, "Books by category retrieved successfully").withQuery(pretty));
    }

    @Operation(
        summary = "Get books by author",
        description = "Retrieve all books by a specific author"
    )
    @GetMapping("/author/{authorName}")
    public ResponseEntity<ApiResponseDTO<List<BookResponseDTO>>> getBooksByAuthor(
            @Parameter(description = "Author name", required = true) @PathVariable String authorName) {
        List<BookResponseDTO> books = bookService.getBooksByAuthor(authorName);

        String raw = QueryCollector.drainAsString();
        String pretty = QueryJsonBuilder.build(raw);

        return ResponseEntity.ok(ApiResponseDTO.success(books, "Books by author retrieved successfully").withQuery(pretty));
    }

    @Operation(
        summary = "Update book status",
        description = "Update the status of a book (1=Available, 2=Borrowed, 3=Damaged, 4=Lost, 5=Expired)"
    )
    @PatchMapping("/{id}/status")
    public ResponseEntity<ApiResponseDTO<BookResponseDTO>> updateBookStatus(
            @Parameter(description = "Book ID", required = true) @PathVariable Integer id,
            @Parameter(description = "New status", required = true) @RequestParam Integer status) {
        BookResponseDTO updatedBook = bookService.updateBookStatus(id, status);

        String raw = QueryCollector.drainAsString();
        String pretty = QueryJsonBuilder.build(raw);

        return ResponseEntity.ok(ApiResponseDTO.success(updatedBook, "Book status updated successfully").withQuery(pretty));
    }

    @Operation(
        summary = "Check book availability",
        description = "Check if a book is available for borrowing"
    )
    @GetMapping("/{id}/availability")
    public ResponseEntity<ApiResponseDTO<Boolean>> checkBookAvailability(
            @Parameter(description = "Book ID", required = true) @PathVariable Integer id) {
        boolean isAvailable = bookService.isBookAvailable(id);

        String raw = QueryCollector.drainAsString();
        String pretty = QueryJsonBuilder.build(raw);

        return ResponseEntity.ok(ApiResponseDTO.success(isAvailable, "Book availability checked successfully").withQuery(pretty));
    }

    @Operation(
        summary = "Get book statistics",
        description = "Get statistics about book counts by status"
    )
    @GetMapping("/statistics")
    public ResponseEntity<ApiResponseDTO<List<Object[]>>> getBookStatistics() {
        List<Object[]> statistics = bookService.getBookCountByStatus();

        String raw = QueryCollector.drainAsString();
        String pretty = QueryJsonBuilder.build(raw);

        return ResponseEntity.ok(ApiResponseDTO.success(statistics, "Book statistics retrieved successfully").withQuery(pretty));
    }

    @Operation(
        summary = "Delete a book",
        description = "Remove a book from the library system. Books that are currently borrowed cannot be deleted."
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Book deleted successfully"),
        @ApiResponse(responseCode = "404", description = "Book not found"),
        @ApiResponse(responseCode = "400", description = "Book cannot be deleted (currently borrowed)")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponseDTO<Void>> deleteBook(
            @Parameter(description = "Book ID", required = true) @PathVariable Integer id) {
        bookService.deleteBook(id);
        return ResponseEntity.ok(ApiResponseDTO.success("Book deleted successfully"));
    }
}