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
 * BillDetail entity representing individual line items in bills
 * 
 * @author Library Management Team
 * @version 1.0.0
 */
@Entity
@Table(name = "bill_detail")
@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class BillDetail {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    private Integer id;

    @NotNull(message = "Bill ID is required")
    @Column(name = "billid", nullable = false)
    private Integer billId;

    @NotNull(message = "Service type is required")
    @Column(name = "service_type", nullable = false)
    private Integer serviceType;

    @Size(max = 255, message = "Description must not exceed 255 characters")
    @Column(name = "description", length = 255)
    private String description;

    @NotNull(message = "Created date is required")
    @Column(name = "created_at", nullable = false)
    private LocalDate createdAt;

    @NotNull(message = "Price is required")
    @Column(name = "price", nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    // Many-to-one relationship with Bill
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "billid", referencedColumnName = "id", insertable = false, updatable = false)
    private Bill bill;

    // One-to-many relationship with BookBorrowDetail
    @OneToMany(mappedBy = "billDetail", fetch = FetchType.LAZY)
    private Set<BookBorrowDetail> bookBorrowDetails;

    /**
     * Constructor without collections to avoid circular references
     */
    public BillDetail(Integer billId, Integer serviceType, String description, LocalDate createdAt, BigDecimal price) {
        this.billId = billId;
        this.serviceType = serviceType;
        this.description = description;
        this.createdAt = createdAt;
        this.price = price;
    }

    /**
     * Enum for service types
     */
    public enum ServiceType {
        LATE_FEE(1),
        ROOM_BOOKING(2),
        BOOK_DAMAGE(3),
        MEMBERSHIP_FEE(4),
        OTHER(5);

        private final int value;

        ServiceType(int value) {
            this.value = value;
        }

        public int getValue() {
            return value;
        }

        public static ServiceType fromValue(int value) {
            for (ServiceType type : ServiceType.values()) {
                if (type.getValue() == value) {
                    return type;
                }
            }
            throw new IllegalArgumentException("Invalid service type value: " + value);
        }
    }
}