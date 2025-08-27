package com.library.management.service;

import com.library.management.dto.request.RoomBookingRequestDTO;
import com.library.management.dto.response.RoomBookingResponseDTO;
import com.library.management.entity.ReadingRoom;
import com.library.management.entity.RoomBooking;
import com.library.management.entity.Reader;
import com.library.management.repository.ReadingRoomRepository;
import com.library.management.repository.RoomBookingRepository;
import com.library.management.repository.ReaderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service implementation for Room Booking operations
 * 
 * @author Library Management Team
 * @version 1.0.0
 */
@Service
@RequiredArgsConstructor
@Transactional
public class RoomBookingServiceImpl implements RoomBookingService {

    private final RoomBookingRepository roomBookingRepository;
    private final ReadingRoomRepository readingRoomRepository;
    private final ReaderRepository readerRepository;

    @Override
    public RoomBookingResponseDTO createRoomBooking(RoomBookingRequestDTO requestDTO) {
        // Validate input
        validateBookingRequest(requestDTO);

        // Check if room exists and is available
        ReadingRoom room = readingRoomRepository.findById(requestDTO.getReadingRoomId())
            .orElseThrow(() -> new RuntimeException("Reading room not found with ID: " + requestDTO.getReadingRoomId()));

        if (!room.isAvailable()) {
            throw new RuntimeException("Reading room is not available for booking");
        }

        // Check if reader exists
        Reader reader = readerRepository.findById(requestDTO.getReaderId())
            .orElseThrow(() -> new RuntimeException("Reader not found with ID: " + requestDTO.getReaderId()));

        // Check for time conflicts
        if (!isRoomAvailable(requestDTO.getReadingRoomId(), requestDTO.getBookingDate(), 
                           requestDTO.getStartTime(), requestDTO.getEndTime())) {
            throw new RuntimeException("Room is not available for the requested time slot");
        }

        // Calculate total fee
        BigDecimal totalFee = calculateBookingFee(requestDTO.getReadingRoomId(), 
                                                requestDTO.getStartTime(), requestDTO.getEndTime());

        // Create room booking
        RoomBooking roomBooking = new RoomBooking(
            requestDTO.getLibrarianId(),
            requestDTO.getReaderId(),
            requestDTO.getBookingDate(),
            requestDTO.getStartTime(),
            requestDTO.getEndTime(),
            totalFee,
            RoomBooking.BookingStatus.CONFIRMED.name()
        );
        roomBooking.setReadingRoom(room);

        RoomBooking savedBooking = roomBookingRepository.save(roomBooking);
        return mapToResponseDTO(savedBooking);
    }

    @Override
    @Transactional(readOnly = true)
    public RoomBookingResponseDTO getRoomBookingById(Integer id) {
        RoomBooking roomBooking = roomBookingRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Room booking not found with ID: " + id));
        return mapToResponseDTO(roomBooking);
    }

    @Override
    @Transactional(readOnly = true)
    public List<RoomBookingResponseDTO> getRoomBookingsByReader(Integer readerId) {
        // Check if reader exists
        if (!readerRepository.existsById(readerId)) {
            throw new RuntimeException("Reader not found with ID: " + readerId);
        }

        List<RoomBooking> bookings = roomBookingRepository.findByReaderId(readerId);
        return bookings.stream()
                .map(this::mapToResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<RoomBookingResponseDTO> getRoomBookingsByDate(LocalDate date) {
        List<RoomBooking> bookings = roomBookingRepository.findByBookingDate(date);
        return bookings.stream()
                .map(this::mapToResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public boolean isRoomAvailable(Integer roomId, LocalDate date, LocalTime startTime, LocalTime endTime) {
        // Check if room exists
        if (!readingRoomRepository.existsById(roomId)) {
            return false;
        }

        // Check for conflicting bookings
        List<RoomBooking> conflicts = roomBookingRepository.findConflictingBookings(roomId, date, startTime, endTime);
        return conflicts.isEmpty();
    }

    @Override
    public RoomBookingResponseDTO cancelRoomBooking(Integer id) {
        RoomBooking roomBooking = roomBookingRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Room booking not found with ID: " + id));

        if (RoomBooking.BookingStatus.CANCELLED.name().equals(roomBooking.getStatus())) {
            throw new RuntimeException("Room booking is already cancelled");
        }

        roomBooking.setStatus(RoomBooking.BookingStatus.CANCELLED.name());
        RoomBooking savedBooking = roomBookingRepository.save(roomBooking);
        return mapToResponseDTO(savedBooking);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Object> getAvailableRooms(LocalDate date, LocalTime startTime, LocalTime endTime) {
        List<ReadingRoom> allRooms = readingRoomRepository.findAll();
        
        return allRooms.stream()
                .filter(room -> room.isAvailable())
                .filter(room -> isRoomAvailable(room.getId(), date, startTime, endTime))
                .map(room -> {
                    return new Object[]{
                        room.getId(),
                        room.getName(),
                        room.getLocation(),
                        room.getCapacity(),
                        room.getHourlyRate(),
                        calculateBookingFee(room.getId(), startTime, endTime)
                    };
                })
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<RoomBookingResponseDTO> getAllRoomBookings() {
        List<RoomBooking> bookings = roomBookingRepository.findAll();
        return bookings.stream()
                .map(this::mapToResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<RoomBookingResponseDTO> getActiveRoomBookings() {
        List<RoomBooking> bookings = roomBookingRepository.findByStatus(RoomBooking.BookingStatus.CONFIRMED.name());
        return bookings.stream()
                .filter(RoomBooking::isActive)
                .map(this::mapToResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public BigDecimal calculateBookingFee(Integer roomId, LocalTime startTime, LocalTime endTime) {
        ReadingRoom room = readingRoomRepository.findById(roomId)
            .orElseThrow(() -> new RuntimeException("Reading room not found with ID: " + roomId));

        Duration duration = Duration.between(startTime, endTime);
        long hours = duration.toHours();
        
        // Round up to the next hour for partial hours
        if (duration.toMinutes() % 60 > 0) {
            hours++;
        }

        return room.getHourlyRate().multiply(BigDecimal.valueOf(hours));
    }

    /**
     * Validate booking request
     */
    private void validateBookingRequest(RoomBookingRequestDTO requestDTO) {
        if (requestDTO.getStartTime().isAfter(requestDTO.getEndTime()) || 
            requestDTO.getStartTime().equals(requestDTO.getEndTime())) {
            throw new RuntimeException("Start time must be before end time");
        }

        if (requestDTO.getBookingDate().isBefore(LocalDate.now())) {
            throw new RuntimeException("Cannot book rooms for past dates");
        }

        // Check if booking is for the same day and start time is in the past
        if (requestDTO.getBookingDate().equals(LocalDate.now()) && 
            requestDTO.getStartTime().isBefore(LocalTime.now())) {
            throw new RuntimeException("Cannot book rooms for past times");
        }

        // Maximum booking duration (e.g., 8 hours)
        Duration duration = Duration.between(requestDTO.getStartTime(), requestDTO.getEndTime());
        if (duration.toHours() > 8) {
            throw new RuntimeException("Maximum booking duration is 8 hours");
        }

        // Minimum booking duration (e.g., 1 hour)
        if (duration.toHours() < 1) {
            throw new RuntimeException("Minimum booking duration is 1 hour");
        }
    }

    /**
     * Map RoomBooking entity to RoomBookingResponseDTO
     */
    private RoomBookingResponseDTO mapToResponseDTO(RoomBooking booking) {
        RoomBookingResponseDTO dto = new RoomBookingResponseDTO();
        dto.setId(booking.getId());
        dto.setReadingRoomId(booking.getReadingRoom() != null ? booking.getReadingRoom().getId() : null);
        dto.setRoomName(booking.getReadingRoom() != null ? booking.getReadingRoom().getName() : null);
        dto.setRoomLocation(booking.getReadingRoom() != null ? booking.getReadingRoom().getLocation() : null);
        dto.setRoomCapacity(booking.getReadingRoom() != null ? booking.getReadingRoom().getCapacity() : null);
        dto.setReaderId(booking.getReaderId());
        dto.setReaderName(booking.getReader() != null ? booking.getReader().getName() : null);
        dto.setReaderEmail(booking.getReader() != null ? booking.getReader().getEmail() : null);
        dto.setLibrarianId(booking.getLibrarianId());
        dto.setBookingDate(booking.getBookingDate());
        dto.setStartTime(booking.getStartTime());
        dto.setEndTime(booking.getEndTime());
        dto.setTotalFee(booking.getTotalFee());
        dto.setStatus(booking.getStatus());
        dto.setDurationHours(booking.getStartTime() != null && booking.getEndTime() != null ? 
            (int) Duration.between(booking.getStartTime(), booking.getEndTime()).toHours() : 0);
        dto.setIsActive(booking.isActive());

        return dto;
    }
}