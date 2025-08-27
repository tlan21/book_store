package com.library.management.service;

import com.library.management.dto.request.BookRequestDTO;
import com.library.management.dto.response.BookResponseDTO;
import com.library.management.entity.Book;
import com.library.management.entity.BookTitle;
import com.library.management.repository.BookRepository;
import com.library.management.repository.BookTitleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service implementation for Book operations
 * 
 * @author Library Management Team
 * @version 1.0.0
 */
@Service
@RequiredArgsConstructor
@Transactional
public class BookServiceImpl implements BookService {

    private final BookRepository bookRepository;
    private final BookTitleRepository bookTitleRepository;

    @Override
    public BookResponseDTO createBook(BookRequestDTO requestDTO) {
        // Validate book title exists
        BookTitle bookTitle = bookTitleRepository.findById(requestDTO.getBookTitleId())
            .orElseThrow(() -> new RuntimeException("Book title not found with ID: " + requestDTO.getBookTitleId()));

        Book book = new Book();
        book.setCode(requestDTO.getCode());
        book.setAcquisitionDate(requestDTO.getAcquisitionDate());
        book.setStatus(requestDTO.getStatus());
        book.setLifespanMonthsLeft(requestDTO.getLifespanMonthsLeft());
        book.setBookTitleId(requestDTO.getBookTitleId());

        Book savedBook = bookRepository.save(book);
        return convertToResponseDTO(savedBook);
    }

    @Override
    public BookResponseDTO updateBook(Integer id, BookRequestDTO requestDTO) {
        Book book = bookRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Book not found with ID: " + id));

        // Validate book title exists if being updated
        if (!requestDTO.getBookTitleId().equals(book.getBookTitleId())) {
            bookTitleRepository.findById(requestDTO.getBookTitleId())
                .orElseThrow(() -> new RuntimeException("Book title not found with ID: " + requestDTO.getBookTitleId()));
        }

        book.setCode(requestDTO.getCode());
        book.setAcquisitionDate(requestDTO.getAcquisitionDate());
        book.setStatus(requestDTO.getStatus());
        book.setLifespanMonthsLeft(requestDTO.getLifespanMonthsLeft());
        book.setBookTitleId(requestDTO.getBookTitleId());

        Book updatedBook = bookRepository.save(book);
        return convertToResponseDTO(updatedBook);
    }

    @Override
    @Transactional(readOnly = true)
    public BookResponseDTO getBookById(Integer id) {
        Book book = bookRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Book not found with ID: " + id));
        return convertToResponseDTO(book);
    }

    @Override
    @Transactional(readOnly = true)
    public List<BookResponseDTO> getAllBooks(Integer page, Integer size, String status, String category, String author) {
        List<Book> books;
        
        if (status != null) {
            try {
                Integer statusValue = Integer.valueOf(status);
                books = bookRepository.findByStatus(statusValue);
            } catch (NumberFormatException e) {
                throw new RuntimeException("Invalid status value: " + status);
            }
        } else if (category != null) {
            books = bookRepository.findBooksByCategory(category);
        } else if (author != null) {
            books = bookRepository.findBooksByAuthor(author);
        } else {
            if (page != null && size != null) {
                Pageable pageable = PageRequest.of(page, size);
                books = bookRepository.findAll(pageable).getContent();
            } else {
                books = bookRepository.findAll();
            }
        }

        return books.stream()
            .map(this::convertToResponseDTO)
            .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<BookResponseDTO> getAvailableBooks() {
        List<Book> books = bookRepository.findAvailableBooks();
        return books.stream()
            .map(this::convertToResponseDTO)
            .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<BookResponseDTO> getBorrowedBooks() {
        List<Book> books = bookRepository.findBorrowedBooks();
        return books.stream()
            .map(this::convertToResponseDTO)
            .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<BookResponseDTO> getBooksExpiringSoon() {
        List<Book> books = bookRepository.findBooksExpiringSoon(24);
        return books.stream()
            .map(this::convertToResponseDTO)
            .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<BookResponseDTO> getBooksByCategory(String categoryName) {
        List<Book> books = bookRepository.findBooksByCategory(categoryName);
        return books.stream()
            .map(this::convertToResponseDTO)
            .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<BookResponseDTO> getBooksByAuthor(String authorName) {
        List<Book> books = bookRepository.findBooksByAuthor(authorName);
        return books.stream()
            .map(this::convertToResponseDTO)
            .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<BookResponseDTO> searchBooksByTitle(String title) {
        List<Book> books = bookRepository.findBooksByTitle(title);
        return books.stream()
            .map(this::convertToResponseDTO)
            .collect(Collectors.toList());
    }

    @Override
    public void deleteBook(Integer id) {
        if (!bookRepository.existsById(id)) {
            throw new RuntimeException("Book not found with ID: " + id);
        }
        bookRepository.deleteById(id);
    }

    @Override
    public BookResponseDTO updateBookStatus(Integer id, Integer status) {
        Book book = bookRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Book not found with ID: " + id));
        
        book.setStatus(status);
        Book updatedBook = bookRepository.save(book);
        return convertToResponseDTO(updatedBook);
    }

    @Override
    public void decreaseBookLifespan(Integer bookId, Integer months) {
        bookRepository.decreaseBookLifespan(bookId, months);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isBookAvailable(Integer bookId) {
        Book book = bookRepository.findById(bookId)
            .orElseThrow(() -> new RuntimeException("Book not found with ID: " + bookId));
        return book.getStatus() == 1; // 1 = Available
    }

    @Override
    @Transactional(readOnly = true)
    public List<BookResponseDTO> getBooksByTitleId(Integer bookTitleId) {
        List<Book> books = bookRepository.findByBookTitleId(bookTitleId);
        return books.stream()
            .map(this::convertToResponseDTO)
            .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<Object[]> getBookCountByStatus() {
        return bookRepository.countBooksByStatus();
    }

    /**
     * Convert Book entity to BookResponseDTO
     */
    private BookResponseDTO convertToResponseDTO(Book book) {
        BookResponseDTO dto = new BookResponseDTO();
        dto.setId(book.getId());
        dto.setCode(book.getCode());
        dto.setAcquisitionDate(book.getAcquisitionDate());
        dto.setStatus(book.getStatus());
        dto.setStatusText(getStatusText(book.getStatus()));
        dto.setLifespanMonthsLeft(book.getLifespanMonthsLeft());
        dto.setBookTitleId(book.getBookTitleId());
        dto.setIsExpiringSoon(book.getLifespanMonthsLeft() < 24);

        // Load book title details if available
        if (book.getBookTitle() != null) {
            dto.setBookTitle(book.getBookTitle().getTitle());
            dto.setPublisher(book.getBookTitle().getPublisher());
            dto.setPublishYear(book.getBookTitle().getPublishYear());
            
            // Load author and category details
            if (book.getBookTitle().getAuthor() != null) {
                dto.setAuthorName(book.getBookTitle().getAuthor().getName());
            }
            if (book.getBookTitle().getBookCategories() != null) {
                dto.setCategoryName(book.getBookTitle().getBookCategories().getName());
            }
        }

        return dto;
    }

    private String getStatusText(Integer status) {
        if (status == null) return "Unknown";
        return switch (status) {
            case 1 -> "Available";
            case 2 -> "Borrowed";
            case 3 -> "Damaged";
            case 4 -> "Lost";
            case 5 -> "Expired";
            default -> "Unknown";
        };
    }
}