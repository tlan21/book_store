package com.library.management.service;

import com.library.management.dto.request.ReaderRequestDTO;
import com.library.management.dto.response.ReaderResponseDTO;

import java.time.LocalDate;
import java.util.List;

/**
 * Service interface for Reader operations
 * 
 * @author Library Management Team
 * @version 1.0.0
 */
public interface ReaderService {

    /**
     * Create a new reader
     */
    ReaderResponseDTO createReader(ReaderRequestDTO requestDTO);

    /**
     * Update an existing reader
     */
    ReaderResponseDTO updateReader(Integer id, ReaderRequestDTO requestDTO);

    /**
     * Get reader by ID
     */
    ReaderResponseDTO getReaderById(Integer id);

    /**
     * Get all readers with pagination
     */
    List<ReaderResponseDTO> getAllReaders(Integer page, Integer size);

    /**
     * Search readers by name
     */
    List<ReaderResponseDTO> searchReadersByName(String name);

    /**
     * Get reader by email
     */
    ReaderResponseDTO getReaderByEmail(String email);

    /**
     * Get readers with fines
     */
    List<ReaderResponseDTO> getReadersWithFines();

    /**
     * Get readers with overdue books
     */
    List<ReaderResponseDTO> getReadersWithOverdueBooks();

    /**
     * Get readers with active borrows
     */
    List<ReaderResponseDTO> getReadersWithActiveBorrows();

    /**
     * Get readers registered within date range
     */
    List<ReaderResponseDTO> getReadersRegisteredBetween(LocalDate startDate, LocalDate endDate);

    /**
     * Delete a reader
     */
    void deleteReader(Integer id);

    /**
     * Update reader's total fines
     */
    ReaderResponseDTO updateReaderFines(Integer id, Integer totalFines);

    /**
     * Check if reader can borrow more books
     */
    boolean canReaderBorrowMore(Integer readerId);

    /**
     * Get readers ordered by most borrowed books
     */
    List<Object[]> getReadersWithMostBorrows();

    /**
     * Get readers ordered by highest fines
     */
    List<Object[]> getReadersOrderedByFines();
}