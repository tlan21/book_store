package com.library.management.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Set;

/**
 * Bill entity representing bills for fines and fees
 * 
 * @author Library Management Team
 * @version 1.0.0
 */
@Entity
@Table(name = "bill")
@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class Bill {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    private Integer id;

    @NotNull(message = "Create date is required")
    @Column(name = "create_at", nullable = false)
    private LocalDate createAt;

    @Size(max = 255, message = "Status must not exceed 255 characters")
    @Column(name = "status", length = 255)
    private String status;

    @NotNull(message = "Discount amount is required")
    @Column(name = "discount_amount", nullable = false, precision = 10, scale = 2)
    private BigDecimal discountAmount;

    @NotNull(message = "Paid amount is required")
    @Column(name = "paid_at", nullable = false, precision = 10, scale = 2)
    private BigDecimal paidAt;

    @Size(max = 255, message = "Note must not exceed 255 characters")
    @Column(name = "note", length = 255)
    private String note;

    // One-to-many relationship with BillDetail
    @OneToMany(mappedBy = "bill", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    private Set<BillDetail> billDetails;

    /**
     * Constructor without collections to avoid circular references
     */
    public Bill(LocalDate createAt, String status, BigDecimal discountAmount, BigDecimal paidAt, String note) {
        this.createAt = createAt;
        this.status = status != null ? status : BillStatus.PENDING.name();
        this.discountAmount = discountAmount != null ? discountAmount : BigDecimal.ZERO;
        this.paidAt = paidAt != null ? paidAt : BigDecimal.ZERO;
        this.note = note;
    }

    /**
     * Enum for bill status
     */
    public enum BillStatus {
        PENDING,
        PAID,
        PARTIALLY_PAID,
        CANCELLED
    }

    /**
     * Calculate total amount from bill details
     */
    public BigDecimal getTotalAmount() {
        if (billDetails == null || billDetails.isEmpty()) {
            return BigDecimal.ZERO;
        }
        return billDetails.stream()
                .map(BillDetail::getPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * Calculate remaining amount to be paid
     */
    public BigDecimal getRemainingAmount() {
        BigDecimal total = getTotalAmount();
        BigDecimal discount = discountAmount != null ? discountAmount : BigDecimal.ZERO;
        BigDecimal paid = paidAt != null ? paidAt : BigDecimal.ZERO;
        return total.subtract(discount).subtract(paid);
    }
}