package com.library.management.repository;

import com.library.management.entity.ReadingRoom;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

/**
 * Repository interface for ReadingRoom entity operations
 */
@Repository
public interface ReadingRoomRepository extends JpaRepository<ReadingRoom, Integer> {

    List<ReadingRoom> findByStatus(String status);
    
    @Query("SELECT rr FROM ReadingRoom rr WHERE rr.capacity >= :minCapacity")
    List<ReadingRoom> findByMinCapacity(@Param("minCapacity") Integer minCapacity);
    
    @Query("SELECT rr FROM ReadingRoom rr WHERE LOWER(rr.location) LIKE LOWER(CONCAT('%', :location, '%'))")
    List<ReadingRoom> findByLocationContainingIgnoreCase(@Param("location") String location);
    
    @Query("SELECT rr FROM ReadingRoom rr WHERE rr.status = 'AVAILABLE' " +
           "AND rr.id NOT IN (" +
           "SELECT DISTINCT rb.readingRoom.id FROM RoomBooking rb " +
           "WHERE rb.bookingDate = :date AND rb.status = 'CONFIRMED' " +
           "AND ((rb.startTime BETWEEN :startTime AND :endTime) " +
           "OR (rb.endTime BETWEEN :startTime AND :endTime) " +
           "OR (rb.startTime <= :startTime AND rb.endTime >= :endTime)))")
    List<ReadingRoom> findAvailableRoomsForTimeSlot(@Param("date") LocalDate date,
                                                   @Param("startTime") LocalTime startTime,
                                                   @Param("endTime") LocalTime endTime);

    /**
     * Find room usage statistics
     */
    @Query("SELECT rr.name, rr.location, rr.status, rr.capacity, " +
           "COUNT(rb) as bookingsToday, " +
           "COALESCE(SUM(rb.totalFee), 0) as todayRevenue " +
           "FROM ReadingRoom rr " +
           "LEFT JOIN rr.roomBookings rb ON rb.bookingDate = CURRENT_DATE " +
           "GROUP BY rr.id, rr.name, rr.location, rr.status, rr.capacity " +
           "ORDER BY bookingsToday DESC")
    List<Object[]> findRoomUsageStats();
}