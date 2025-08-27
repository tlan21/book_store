package com.library.management.repository;

import com.library.management.entity.RoomBooking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

/**
 * Repository interface for RoomBooking entity operations
 */
@Repository
public interface RoomBookingRepository extends JpaRepository<RoomBooking, Integer> {

    List<RoomBooking> findByReaderId(Integer readerId);
    List<RoomBooking> findByBookingDate(LocalDate bookingDate);
    List<RoomBooking> findByStatus(String status);
    
    @Query("SELECT rb FROM RoomBooking rb WHERE rb.bookingDate = :date AND rb.status = 'CONFIRMED'")
    List<RoomBooking> findConfirmedBookingsOnDate(@Param("date") LocalDate date);
    
    @Query("SELECT rb FROM RoomBooking rb " +
           "WHERE rb.readingRoom.id = :roomId AND rb.bookingDate = :date " +
           "AND rb.status = 'CONFIRMED' " +
           "AND ((rb.startTime BETWEEN :startTime AND :endTime) " +
           "OR (rb.endTime BETWEEN :startTime AND :endTime) " +
           "OR (rb.startTime <= :startTime AND rb.endTime >= :endTime))")
    List<RoomBooking> findConflictingBookings(@Param("roomId") Integer roomId, 
                                            @Param("date") LocalDate date,
                                            @Param("startTime") LocalTime startTime, 
                                            @Param("endTime") LocalTime endTime);
    
    @Query("SELECT rb FROM RoomBooking rb WHERE rb.bookingDate BETWEEN :startDate AND :endDate")
    List<RoomBooking> findBookingsBetween(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);

    /**
     * Find total room revenue
     */
    @Query("SELECT SUM(rb.totalFee) FROM RoomBooking rb WHERE rb.status = 'CONFIRMED'")
    List<Object[]> findTotalRoomRevenue();
}