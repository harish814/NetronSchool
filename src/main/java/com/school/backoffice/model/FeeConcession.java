package com.school.backoffice.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "fee_concessions", indexes = {
    @Index(name = "idx_fee_concession_student", columnList = "student_id"),
    @Index(name = "idx_fee_concession_invoice", columnList = "invoice_id"),
    @Index(name = "idx_fee_concession_type", columnList = "type"),
    @Index(name = "idx_fee_concession_status", columnList = "status")
})
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class FeeConcession {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    private Long id;

    @NotBlank(message = "Concession code is required")
    @Size(max = 50)
    @Column(name = "concession_code", nullable = false, unique = true)
    private String concessionCode;

    @NotNull(message = "Student is required")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "invoice_id")
    private FeeInvoice invoice; // Null means applies to all invoices

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ConcessionType type = ConcessionType.SCHOLARSHIP;

    @Size(max = 100)
    private String name; // e.g., "Merit Scholarship", "Sibling Discount"

    @Size(max = 500)
    private String description;

    @NotNull(message = "Concession amount or percentage is required")
    @Column(name = "concession_amount", precision = 12, scale = 2)
    private BigDecimal concessionAmount;

    @Column(name = "concession_percentage", precision = 5, scale = 2)
    private BigDecimal concessionPercentage; // Alternative to fixed amount

    @Column(name = "is_percentage")
    @Builder.Default
    private Boolean isPercentage = false;

    @Column(name = "max_amount", precision = 12, scale = 2)
    private BigDecimal maxAmount; // Cap for percentage-based concessions

    @Column(name = "valid_from", nullable = false)
    private LocalDate validFrom = LocalDate.now();

    @Column(name = "valid_to")
    private LocalDate validTo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ConcessionStatus status = ConcessionStatus.ACTIVE;

    @Column(name = "approved_by")
    private Long approvedBy;

    @Column(name = "approved_at")
    private LocalDateTime approvedAt;

    @Column(name = "applicable_components", columnDefinition = "TEXT")
    private String applicableComponents; // JSON array of component types

    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    public enum ConcessionType {
        SCHOLARSHIP, SIBLING_DISCOUNT, STAFF_CHILD, ALUMNI_CHILD, 
        EARLY_BIRD, LOYALTY, FINANCIAL_AID, SPORTS_QUOTA, 
        MERIT_BASED, NEED_BASED, OTHER
    }

    public enum ConcessionStatus {
        PENDING, ACTIVE, EXPIRED, REVOKED, UTILIZED
    }

    public boolean isValidForDate(LocalDate date) {
        return status == ConcessionStatus.ACTIVE 
                && !date.isBefore(validFrom) 
                && (validTo == null || !date.isAfter(validTo));
    }

    public BigDecimal calculateConcession(BigDecimal originalAmount) {
        if (isPercentage && concessionPercentage != null) {
            BigDecimal calculated = originalAmount.multiply(concessionPercentage).divide(BigDecimal.valueOf(100));
            if (maxAmount != null && calculated.compareTo(maxAmount) > 0) {
                return maxAmount;
            }
            return calculated;
        }
        return concessionAmount != null ? concessionAmount : BigDecimal.ZERO;
    }
}
