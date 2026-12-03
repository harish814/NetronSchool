package com.school.backoffice.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "fee_payments", indexes = {
    @Index(name = "idx_fee_payment_invoice", columnList = "invoice_id"),
    @Index(name = "idx_fee_payment_student", columnList = "student_id"),
    @Index(name = "idx_fee_payment_receipt_number", columnList = "receipt_number", unique = true),
    @Index(name = "idx_fee_payment_date", columnList = "payment_date"),
    @Index(name = "idx_fee_payment_mode", columnList = "payment_mode"),
    @Index(name = "idx_fee_payment_status", columnList = "status")
})
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@ToString(exclude = {"invoice", "allocations"})
public class FeePayment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    private Long id;

    @NotBlank(message = "Receipt number is required")
    @Size(max = 50)
    @Column(name = "receipt_number", nullable = false, unique = true)
    private String receiptNumber;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "invoice_id", nullable = false)
    private FeeInvoice invoice;

    @NotNull(message = "Student is required")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    @NotNull(message = "Payment date is required")
    @Column(name = "payment_date", nullable = false)
    private LocalDate paymentDate = LocalDate.now();

    @NotNull(message = "Amount is required")
    @DecimalMin(value = "0.01", message = "Amount must be greater than 0")
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PaymentMode paymentMode = PaymentMode.CASH;

    @Size(max = 100)
    @Column(name = "transaction_reference")
    private String transactionReference; // Cheque no, UPI ref, transaction ID

    @Size(max = 100)
    @Column(name = "bank_name")
    private String bankName;

    @Size(max = 50)
    @Column(name = "cheque_number")
    private String chequeNumber;

    @Column(name = "cheque_date")
    private LocalDate chequeDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PaymentStatus status = PaymentStatus.COMPLETED;

    @Column(name = "received_by")
    private Long receivedBy; // User ID who received payment

    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;

    @Column(name = "receipt_generated")
    @Builder.Default
    private Boolean receiptGenerated = false;

    @Column(name = "receipt_generated_at")
    private LocalDateTime receiptGeneratedAt;

    @OneToMany(mappedBy = "payment", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private Set<FeePaymentAllocation> allocations = new HashSet<>();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "refunded_by")
    private User refundedBy;

    @Column(name = "refunded_at")
    private LocalDateTime refundedAt;

    @Column(name = "refund_reason")
    private String refundReason;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    public enum PaymentMode {
        CASH, CHEQUE, DEMAND_DRAFT, ONLINE, UPI, CARD, NET_BANKING, WALLET, BANK_TRANSFER, OTHER
    }

    public enum PaymentStatus {
        PENDING, COMPLETED, FAILED, REFUNDED, PARTIALLY_REFUNDED, BOUNCED
    }

    public boolean isOnlinePayment() {
        return paymentMode == PaymentMode.ONLINE || paymentMode == PaymentMode.UPI 
                || paymentMode == PaymentMode.CARD || paymentMode == PaymentMode.NET_BANKING
                || paymentMode == PaymentMode.WALLET || paymentMode == PaymentMode.BANK_TRANSFER;
    }
}
