package com.library.management.service;

import com.library.management.dto.request.ReaderRequestDTO;
import com.library.management.dto.response.ReaderResponseDTO;
import com.library.management.entity.Reader;
import com.library.management.repository.ReaderRepository;
import com.library.management.repository.BorrowSessionsRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service implementation for Reader operations
 * 
 * @author Library Management Team
 * @version 1.0.0
 */
@Service
@RequiredArgsConstructor
@Transactional
public class ReaderServiceImpl implements ReaderService {

    private final ReaderRepository readerRepository;
    private final BorrowSessionsRepository borrowSessionsRepository;

    @Override
    public ReaderResponseDTO createReader(ReaderRequestDTO requestDTO) {
        // Check if email already exists
        if (readerRepository.existsByEmail(requestDTO.getEmail())) {
            throw new RuntimeException("Reader with email " + requestDTO.getEmail() + " already exists");
        }

        Reader reader = new Reader();
        reader.setName(requestDTO.getName());
        reader.setEmail(requestDTO.getEmail());
        reader.setPhone(requestDTO.getPhone());
        reader.setAddress(requestDTO.getAddress());
        reader.setDateOfBirth(requestDTO.getDateOfBirth());
        reader.setRegistrationDate(LocalDate.now());
        reader.setTotalFines(0);

        Reader savedReader = readerRepository.save(reader);
        return convertToResponseDTO(savedReader);
    }

    @Override
    public ReaderResponseDTO updateReader(Integer id, ReaderRequestDTO requestDTO) {
        Reader reader = readerRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Reader not found with ID: " + id));

        // Check if email is being changed and if new email already exists
        if (!reader.getEmail().equals(requestDTO.getEmail()) && 
            readerRepository.existsByEmail(requestDTO.getEmail())) {
            throw new RuntimeException("Reader with email " + requestDTO.getEmail() + " already exists");
        }

        reader.setName(requestDTO.getName());
        reader.setEmail(requestDTO.getEmail());
        reader.setPhone(requestDTO.getPhone());
        reader.setAddress(requestDTO.getAddress());
        reader.setDateOfBirth(requestDTO.getDateOfBirth());

        Reader updatedReader = readerRepository.save(reader);
        return convertToResponseDTO(updatedReader);
    }

    @Override
    @Transactional(readOnly = true)
    public ReaderResponseDTO getReaderById(Integer id) {
        Reader reader = readerRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Reader not found with ID: " + id));
        return convertToResponseDTO(reader);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReaderResponseDTO> getAllReaders(Integer page, Integer size) {
        List<Reader> readers;
        
        if (page != null && size != null) {
            Pageable pageable = PageRequest.of(page, size);
            readers = readerRepository.findAll(pageable).getContent();
        } else {
            readers = readerRepository.findAll();
        }

        return readers.stream()
            .map(this::convertToResponseDTO)
            .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReaderResponseDTO> searchReadersByName(String name) {
        List<Reader> readers = readerRepository.findByNameContainingIgnoreCase(name);
        return readers.stream()
            .map(this::convertToResponseDTO)
            .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public ReaderResponseDTO getReaderByEmail(String email) {
        Reader reader = readerRepository.findByEmail(email)
            .orElseThrow(() -> new RuntimeException("Reader not found with email: " + email));
        return convertToResponseDTO(reader);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReaderResponseDTO> getReadersWithFines() {
        List<Reader> readers = readerRepository.findReadersWithFinesGreaterThan(0);
        return readers.stream()
            .map(this::convertToResponseDTO)
            .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReaderResponseDTO> getReadersWithOverdueBooks() {
        List<Reader> readers = readerRepository.findReadersWithOverdueBooks(LocalDate.now());
        return readers.stream()
            .map(this::convertToResponseDTO)
            .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReaderResponseDTO> getReadersWithActiveBorrows() {
        List<Reader> readers = readerRepository.findReadersWithActiveBorrowSessions();
        return readers.stream()
            .map(this::convertToResponseDTO)
            .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReaderResponseDTO> getReadersRegisteredBetween(LocalDate startDate, LocalDate endDate) {
        List<Reader> readers = readerRepository.findReadersRegisteredBetween(startDate, endDate);
        return readers.stream()
            .map(this::convertToResponseDTO)
            .collect(Collectors.toList());
    }

    @Override
    public void deleteReader(Integer id) {
        Reader reader = readerRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Reader not found with ID: " + id));

        // Check if reader has active borrows
        Integer activeBorrows = readerRepository.countActiveBorrowedBooks(id);
        if (activeBorrows != null && activeBorrows > 0) {
            throw new RuntimeException("Cannot delete reader with active borrowed books");
        }

        readerRepository.deleteById(id);
    }

    @Override
    public ReaderResponseDTO updateReaderFines(Integer id, Integer totalFines) {
        Reader reader = readerRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Reader not found with ID: " + id));

        reader.setTotalFines(totalFines);
        Reader updatedReader = readerRepository.save(reader);
        return convertToResponseDTO(updatedReader);
    }

    @Override
    @Transactional(readOnly = true)
    public boolean canReaderBorrowMore(Integer readerId) {
        Integer currentBorrows = readerRepository.countActiveBorrowedBooks(readerId);
        return currentBorrows == null || currentBorrows < 50;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Object[]> getReadersWithMostBorrows() {
        return readerRepository.findReadersWithMostBorrowedBooks();
    }

    @Override
    @Transactional(readOnly = true)
    public List<Object[]> getReadersOrderedByFines() {
        return readerRepository.findReadersOrderedByFines(LocalDate.now());
    }

    /**
     * Convert Reader entity to response DTO
     */
    private ReaderResponseDTO convertToResponseDTO(Reader reader) {
        ReaderResponseDTO dto = new ReaderResponseDTO();
        dto.setId(reader.getId());
        dto.setName(reader.getName());
        dto.setEmail(reader.getEmail());
        dto.setPhone(reader.getPhone());
        dto.setAddress(reader.getAddress());
        dto.setDateOfBirth(reader.getDateOfBirth());
        dto.setRegistrationDate(reader.getRegistrationDate());
        dto.setTotalFines(reader.getTotalFines());

        // Calculate additional statistics
        Integer activeBorrows = readerRepository.countActiveBorrowedBooks(reader.getId());
        dto.setActiveBorrowedBooks(activeBorrows != null ? activeBorrows : 0);

        // Check for overdue books
        List<Reader> readersWithOverdue = readerRepository.findReadersWithOverdueBooks(LocalDate.now());
        dto.setHasOverdueBooks(readersWithOverdue.stream()
            .anyMatch(r -> r.getId().equals(reader.getId())));

        return dto;
    }
}