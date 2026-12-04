package com.school.backoffice.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "fee_invoices", indexes = {
    @Index(name = "idx_invoice_number", columnList = "invoiceNumber", unique = true),
    @Index(name = "idx_invoice_student", columnList = "student_id"),
    @Index(name = "idx_invoice_class", columnList = "class_id"),
    @Index(name = "idx_invoice_status", columnList = "status"),
    @Index(name = "idx_invoice_due_date", columnList = "dueDate"),
    @Index(name = "idx_invoice_date", columnList = "invoiceDate")
})
@EntityListeners(AuditingEntityListener.class)
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class FeeInvoice {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    private Long id;

    @NotBlank
    @Column(name = "invoice_number", nullable = false, unique = true, length = 50)
    private String invoiceNumber;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "class_id")
    private Clazz classEntity;

    @NotNull
    @Column(name = "invoice_date", nullable = false)
    private LocalDate invoiceDate;

    @NotNull
    @Column(name = "due_date", nullable = false)
    private LocalDate dueDate;

    @PositiveOrZero
    @Column(name = "total_amount", nullable = false, precision = 10, scale = 2)
    private BigDecimal totalAmount;

    @PositiveOrZero
    @Column(name = "subtotal", precision = 10, scale = 2)
    @Builder.Default
    private BigDecimal subtotal = BigDecimal.ZERO;

    @PositiveOrZero
    @Column(name = "paid_amount", precision = 10, scale = 2)
    @Builder.Default
    private BigDecimal paidAmount = BigDecimal.ZERO;

    @PositiveOrZero
    @Column(name = "balance_amount", precision = 10, scale = 2)
    @Builder.Default
    private BigDecimal balanceAmount = BigDecimal.ZERO;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    @Builder.Default
    private Status status = Status.PENDING;

    @Column(name = "concession_amount", precision = 10, scale = 2)
    @Builder.Default
    private BigDecimal concessionAmount = BigDecimal.ZERO;

    @Column(name = "late_fee_amount", precision = 10, scale = 2)
    private BigDecimal lateFeeAmount;

    @Column(name = "cancellation_reason", length = 500)
    private String cancellationReason;

    @Column(name = "cancelled_at")
    private LocalDateTime cancelledAt;

    @Column(length = 500)
    private String notes;

    @OneToMany(mappedBy = "invoice", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<FeeInvoiceItem> items = new ArrayList<>();

    @OneToMany(mappedBy = "invoice", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<FeePayment> payments = new ArrayList<>();

    @ManyToMany
    @JoinTable(
        name = "invoice_concessions",
        joinColumns = @JoinColumn(name = "invoice_id"),
        inverseJoinColumns = @JoinColumn(name = "concession_id")
    )
    @Builder.Default
    private List<FeeConcession> concessions = new ArrayList<>();

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    public void calculateTotals() {
        this.subtotal = items.stream()
            .map(FeeInvoiceItem::getLineTotal)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        this.totalAmount = this.subtotal.subtract(this.concessionAmount).add(this.lateFeeAmount != null ? this.lateFeeAmount : BigDecimal.ZERO);
        this.balanceAmount = this.totalAmount.subtract(this.paidAmount);
        updateStatus();
    }

    public void updateStatus() {
        if (balanceAmount.compareTo(BigDecimal.ZERO) <= 0) {
            this.status = Status.PAID;
        } else if (paidAmount.compareTo(BigDecimal.ZERO) > 0) {
            this.status = Status.PARTIALLY_PAID;
        } else if (dueDate.isBefore(LocalDate.now())) {
            this.status = Status.OVERDUE;
        } else {
            this.status = Status.PENDING;
        }
    }

    public boolean isOverdue() {
        return dueDate.isBefore(LocalDate.now()) && 
               (status == Status.PENDING || status == Status.PARTIALLY_PAID);
    }

    public enum Status {
        PENDING, PARTIALLY_PAID, PAID, OVERDUE, CANCELLED, REFUNDED
    }
}
