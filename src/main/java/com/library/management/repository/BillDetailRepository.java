package com.library.management.repository;

import com.library.management.entity.BillDetail;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

/**
 * Repository interface for BillDetail entity operations
 */
@Repository
public interface BillDetailRepository extends JpaRepository<BillDetail, Integer> {

    List<BillDetail> findByBillId(Integer billId);
    List<BillDetail> findByServiceType(Integer serviceType);
    
    @Query("SELECT bd FROM BillDetail bd WHERE bd.createdAt BETWEEN :startDate AND :endDate")
    List<BillDetail> findBillDetailsBetween(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);
    
    @Query("SELECT bd.serviceType, COUNT(bd), SUM(bd.price) FROM BillDetail bd GROUP BY bd.serviceType")
    List<Object[]> findRevenueByServiceType();
}