package com.library.management.service;

import com.library.management.dto.request.BorrowRequestDTO;
import com.library.management.dto.request.ReturnBookRequestDTO;
import com.library.management.dto.response.BorrowSessionResponseDTO;
import com.library.management.entity.*;
import com.library.management.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service implementation for Borrowing operations with complex business logic
 * 
 * @author Library Management Team
 * @version 1.0.0
 */
@Service
@RequiredArgsConstructor
@Transactional
public class BorrowServiceImpl implements BorrowService {

    private final BorrowSessionsRepository borrowSessionsRepository;
    private final BookBorrowDetailRepository bookBorrowDetailRepository;
    private final BookRepository bookRepository;
    private final BookTitleRepository bookTitleRepository;
    private final BookCategoriesRepository bookCategoriesRepository;
    private final ReaderRepository readerRepository;
    private final LibrarianRepository librarianRepository;
    private final BillRepository billRepository;
    private final BillDetailRepository billDetailRepository;

    @Override
    public BorrowSessionResponseDTO borrowBooks(BorrowRequestDTO requestDTO) {
        // Validate reader exists
        Reader reader = readerRepository.findById(requestDTO.getReaderId())
            .orElseThrow(() -> new RuntimeException("Reader not found with ID: " + requestDTO.getReaderId()));

        // Validate librarian exists
        Librarian librarian = librarianRepository.findById(requestDTO.getLibrarianId())
            .orElseThrow(() -> new RuntimeException("Librarian not found with ID: " + requestDTO.getLibrarianId()));

        // Check borrowing limits
        if (!canReaderBorrowBooks(requestDTO.getReaderId(), requestDTO.getBookIds().size())) {
            throw new RuntimeException("Reader has reached borrowing limit. Maximum 50 books can be borrowed at once.");
        }

        // Validate book count per session (max 10)
        if (requestDTO.getBookIds().size() > 10) {
            throw new RuntimeException("Maximum 10 books can be borrowed per session");
        }

        // Validate all books are available
        List<Book> booksToBorrow = new ArrayList<>();
        for (Integer bookId : requestDTO.getBookIds()) {
            Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new RuntimeException("Book not found with ID: " + bookId));
            
            if (book.getStatus() != 1) {
                throw new RuntimeException("Book with ID " + bookId + " is not available for borrowing");
            }
            booksToBorrow.add(book);
        }

        // Create borrow session
        BorrowSessions borrowSession = new BorrowSessions();
        borrowSession.setReaderId(requestDTO.getReaderId());
        borrowSession.setLibrarianId(requestDTO.getLibrarianId());
        borrowSession.setBorrowDate(requestDTO.getBorrowDate());
        borrowSession.setTotalBooks(requestDTO.getBookIds().size());
        borrowSession.setTotalFine(0);

        BorrowSessions savedSession = borrowSessionsRepository.save(borrowSession);

        // Create bill for potential late fees
        Bill bill = new Bill();
        bill.setCreateAt(LocalDate.now());
        bill.setStatus("PENDING");
        bill.setDiscountAmount(java.math.BigDecimal.ZERO);
        bill.setPaidAt(java.math.BigDecimal.ZERO);
        bill.setNote("Potential late fees for borrow session " + savedSession.getId());
        Bill savedBill = billRepository.save(bill);

        // Create bill detail for late fees
        BillDetail billDetail = new BillDetail();
        billDetail.setBillId(savedBill.getId());
        billDetail.setServiceType(1); // Late fee service type
        billDetail.setDescription("Late fee placeholder");
        billDetail.setCreatedAt(LocalDate.now());
        billDetail.setPrice(java.math.BigDecimal.ZERO);
        BillDetail savedBillDetail = billDetailRepository.save(billDetail);

        // Process each book
        for (Book book : booksToBorrow) {
            // Update book status to borrowed
            book.setStatus(2); // 2 = Borrowed
            bookRepository.save(book);

            // Decrease book lifespan by 1 month
            book.setLifespanMonthsLeft(book.getLifespanMonthsLeft() - 1);
            bookRepository.save(book);

            // Get book title and category for due date calculation
            BookTitle bookTitle = bookTitleRepository.findById(book.getBookTitleId())
                .orElseThrow(() -> new RuntimeException("Book title not found"));
            
            BookCategories category = bookCategoriesRepository.findById(bookTitle.getBookCategoriesId())
                .orElseThrow(() -> new RuntimeException("Book category not found"));

            // Calculate due date based on category (default borrowing period)
            LocalDate dueDate = calculateDueDate(requestDTO.getBorrowDate(), category);

            // Create book borrow detail
            BookBorrowDetail borrowDetail = new BookBorrowDetail();
            borrowDetail.setBookId(book.getId());
            borrowDetail.setBorrowSessionsId(savedSession.getId());
            borrowDetail.setBillDetailId(savedBillDetail.getId());
            borrowDetail.setBookTitleId(book.getBookTitleId());
            borrowDetail.setDueDate(dueDate);
            borrowDetail.setFineAmount(0);

            bookBorrowDetailRepository.save(borrowDetail);
        }

        return convertToResponseDTO(savedSession);
    }

    @Override
    public BorrowSessionResponseDTO returnBooks(ReturnBookRequestDTO requestDTO) {
        // Validate borrow session exists
        BorrowSessions borrowSession = borrowSessionsRepository.findById(requestDTO.getBorrowSessionId())
            .orElseThrow(() -> new RuntimeException("Borrow session not found with ID: " + requestDTO.getBorrowSessionId()));

        if (borrowSession.getReturnDate() != null) {
            throw new RuntimeException("Books have already been returned for this session");
        }

        // Validate librarian exists
        Librarian librarian = librarianRepository.findById(requestDTO.getLibrarianId())
            .orElseThrow(() -> new RuntimeException("Librarian not found with ID: " + requestDTO.getLibrarianId()));

        Integer totalFine = 0;

        // Process each book return
        for (Integer bookId : requestDTO.getBookIds()) {
            // Find book borrow detail
            BookBorrowDetail borrowDetail = bookBorrowDetailRepository.findByBorrowSessionsId(borrowSession.getId())
                .stream()
                .filter(detail -> detail.getBookId().equals(bookId))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("Book borrow detail not found for book ID: " + bookId));

            // Update book status to available
            Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new RuntimeException("Book not found with ID: " + bookId));
            book.setStatus(1); // 1 = Available
            bookRepository.save(book);

            // Calculate late fee if overdue
            if (requestDTO.getReturnDate().isAfter(borrowDetail.getDueDate())) {
                long daysOverdue = ChronoUnit.DAYS.between(borrowDetail.getDueDate(), requestDTO.getReturnDate());
                Integer lateFee = calculateLateFee(borrowDetail.getBookTitleId(), (int) daysOverdue);
                
                borrowDetail.setFineAmount(lateFee);
                totalFine += lateFee;
                bookBorrowDetailRepository.save(borrowDetail);
            }
        }

        // Update borrow session
        borrowSession.setReturnDate(requestDTO.getReturnDate());
        borrowSession.setTotalFine(totalFine);
        BorrowSessions updatedSession = borrowSessionsRepository.save(borrowSession);

        // Update reader's total fines
        Reader reader = readerRepository.findById(borrowSession.getReaderId())
            .orElseThrow(() -> new RuntimeException("Reader not found"));
        reader.setTotalFines(reader.getTotalFines() + totalFine);
        readerRepository.save(reader);

        return convertToResponseDTO(updatedSession);
    }

    @Override
    @Transactional(readOnly = true)
    public BorrowSessionResponseDTO getBorrowSessionById(Integer id) {
        BorrowSessions borrowSession = borrowSessionsRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Borrow session not found with ID: " + id));
        return convertToResponseDTO(borrowSession);
    }

    @Override
    @Transactional(readOnly = true)
    public List<BorrowSessionResponseDTO> getBorrowSessionsByReader(Integer readerId) {
        List<BorrowSessions> sessions = borrowSessionsRepository.findByReaderId(readerId);
        return sessions.stream()
            .map(this::convertToResponseDTO)
            .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<BorrowSessionResponseDTO> getActiveBorrowSessions() {
        List<BorrowSessions> sessions = borrowSessionsRepository.findActiveBorrowSessions();
        return sessions.stream()
            .map(this::convertToResponseDTO)
            .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<BorrowSessionResponseDTO> getOverdueBorrowSessions() {
        List<BorrowSessions> sessions = borrowSessionsRepository.findOverdueBorrowSessions(LocalDate.now());
        return sessions.stream()
            .map(this::convertToResponseDTO)
            .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<BorrowSessionResponseDTO> getBorrowSessionsBetween(LocalDate startDate, LocalDate endDate) {
        List<BorrowSessions> sessions = borrowSessionsRepository.findBorrowSessionsBetween(startDate, endDate);
        return sessions.stream()
            .map(this::convertToResponseDTO)
            .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<BorrowSessionResponseDTO.BookBorrowDetailDTO> getCurrentlyBorrowedBooks() {
        List<BookBorrowDetail> details = bookBorrowDetailRepository.findCurrentlyBorrowedBooks();
        return details.stream()
            .map(this::convertToBookBorrowDetailDTO)
            .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<BorrowSessionResponseDTO.BookBorrowDetailDTO> getOverdueBooks() {
        List<BookBorrowDetail> details = bookBorrowDetailRepository.findOverdueBooks(LocalDate.now());
        return details.stream()
            .map(this::convertToBookBorrowDetailDTO)
            .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<BorrowSessionResponseDTO.BookBorrowDetailDTO> getBooksDueSoon() {
        LocalDate today = LocalDate.now();
        LocalDate nextWeek = today.plusDays(7);
        List<BookBorrowDetail> details = bookBorrowDetailRepository.findBooksDueSoon(today, nextWeek);
        return details.stream()
            .map(this::convertToBookBorrowDetailDTO)
            .collect(Collectors.toList());
    }

    @Override
    public Integer calculateLateFee(Integer bookTitleId, Integer daysOverdue) {
        BookTitle bookTitle = bookTitleRepository.findById(bookTitleId)
            .orElseThrow(() -> new RuntimeException("Book title not found"));
        
        BookCategories category = bookCategoriesRepository.findById(bookTitle.getBookCategoriesId())
            .orElseThrow(() -> new RuntimeException("Book category not found"));

        try {
            Integer baseFee = Integer.parseInt(category.getLateFeeBase());
            Integer dailyFee = Integer.parseInt(category.getLateFeePerDay());
            return baseFee + (dailyFee * daysOverdue);
        } catch (NumberFormatException e) {
            throw new RuntimeException("Invalid fee configuration for category: " + category.getName());
        }
    }

    @Override
    @Transactional(readOnly = true)
    public boolean canReaderBorrowBooks(Integer readerId, Integer bookCount) {
        Integer currentlyBorrowed = getActiveBorrowedBookCount(readerId);
        return (currentlyBorrowed + bookCount) <= 50;
    }

    @Override
    @Transactional(readOnly = true)
    public Integer getActiveBorrowedBookCount(Integer readerId) {
        Integer count = borrowSessionsRepository.countActiveBorrowedBooksByReader(readerId);
        return count != null ? count : 0;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Object[]> getReadersWithOverdueBooks() {
        return borrowSessionsRepository.findReadersWithOverdueBooks(LocalDate.now());
    }

    @Override
    @Transactional(readOnly = true)
    public List<Object[]> getMostBorrowedBookTitles() {
        return bookBorrowDetailRepository.findMostBorrowedBookTitles();
    }

    @Override
    public BorrowSessionResponseDTO extendDueDate(Integer sessionId, LocalDate newDueDate) {
        BorrowSessions borrowSession = borrowSessionsRepository.findById(sessionId)
            .orElseThrow(() -> new RuntimeException("Borrow session not found with ID: " + sessionId));

        if (borrowSession.getReturnDate() != null) {
            throw new RuntimeException("Cannot extend due date for completed session");
        }

        borrowSession.setDueDate(newDueDate);
        BorrowSessions updatedSession = borrowSessionsRepository.save(borrowSession);

        // Update all book borrow details for this session
        List<BookBorrowDetail> details = bookBorrowDetailRepository.findByBorrowSessionsId(sessionId);
        for (BookBorrowDetail detail : details) {
            detail.setDueDate(newDueDate);
            bookBorrowDetailRepository.save(detail);
        }

        return convertToResponseDTO(updatedSession);
    }

    /**
     * Calculate due date based on book category rules
     */
    private LocalDate calculateDueDate(LocalDate borrowDate, BookCategories category) {
        // Default borrowing period based on category type
        int borrowingDays = switch (category.getName().toLowerCase()) {
            case "fiction", "children" -> 14; // 2 weeks for fiction and children books
            case "reference" -> 7; // 1 week for reference books
            case "science", "technology" -> 21; // 3 weeks for science/tech books
            default -> 14; // default 2 weeks
        };
        return borrowDate.plusDays(borrowingDays);
    }

    /**
     * Convert BorrowSessions entity to response DTO
     */
    private BorrowSessionResponseDTO convertToResponseDTO(BorrowSessions session) {
        BorrowSessionResponseDTO dto = new BorrowSessionResponseDTO();
        dto.setId(session.getId());
        dto.setReaderId(session.getReaderId());
        dto.setLibrarianId(session.getLibrarianId());
        dto.setBorrowDate(session.getBorrowDate());
        dto.setDueDate(session.getDueDate());
        dto.setReturnDate(session.getReturnDate());
        dto.setTotalBooks(session.getTotalBooks());
        dto.setTotalFine(session.getTotalFine());
        dto.setIsOverdue(session.isOverdue());
        dto.setDaysOverdue(session.isOverdue() ? 
            ChronoUnit.DAYS.between(session.getDueDate(), LocalDate.now()) : 0);
        dto.setStatus(session.isCompleted() ? "COMPLETED" : 
                     (session.isOverdue() ? "OVERDUE" : "ACTIVE"));

        // Load reader and librarian details
        if (session.getReader() != null) {
            dto.setReaderName(session.getReader().getName());
            dto.setReaderEmail(session.getReader().getEmail());
        }
        if (session.getLibrarian() != null) {
            dto.setLibrarianName(session.getLibrarian().getName());
        }

        // Load borrowed books details
        List<BookBorrowDetail> details = bookBorrowDetailRepository.findByBorrowSessionsId(session.getId());
        List<BorrowSessionResponseDTO.BookBorrowDetailDTO> borrowedBooks = details.stream()
            .map(this::convertToBookBorrowDetailDTO)
            .collect(Collectors.toList());
        dto.setBorrowedBooks(borrowedBooks);

        return dto;
    }

    /**
     * Convert BookBorrowDetail entity to DTO
     */
    private BorrowSessionResponseDTO.BookBorrowDetailDTO convertToBookBorrowDetailDTO(BookBorrowDetail detail) {
        BorrowSessionResponseDTO.BookBorrowDetailDTO dto = new BorrowSessionResponseDTO.BookBorrowDetailDTO();
        dto.setBookId(detail.getBookId());
        dto.setDueDate(detail.getDueDate());
        dto.setFineAmount(detail.getFineAmount());
        dto.setIsOverdue(detail.isOverdue());
        dto.setDaysOverdue(detail.getDaysOverdue());

        // Load book title and author details
        if (detail.getBookTitle() != null) {
            dto.setBookTitle(detail.getBookTitle().getTitle());
            if (detail.getBookTitle().getAuthor() != null) {
                dto.setAuthorName(detail.getBookTitle().getAuthor().getName());
            }
            if (detail.getBookTitle().getBookCategories() != null) {
                dto.setCategoryName(detail.getBookTitle().getBookCategories().getName());
            }
        }

        return dto;
    }
}