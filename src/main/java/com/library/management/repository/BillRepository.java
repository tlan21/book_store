package com.library.management.repository;

import com.library.management.entity.Bill;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

/**
 * Repository interface for Bill entity operations
 */
@Repository
public interface BillRepository extends JpaRepository<Bill, Integer> {

    List<Bill> findByStatus(String status);
    
    @Query("SELECT b FROM Bill b WHERE b.createAt BETWEEN :startDate AND :endDate")
    List<Bill> findBillsBetween(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);
    
    @Query("SELECT b FROM Bill b WHERE b.status = 'PENDING' ORDER BY b.createAt ASC")
    List<Bill> findPendingBills();
}