package com.school.backoffice.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "fee_receipts", indexes = {
    @Index(name = "idx_fee_receipt_payment", columnList = "payment_id", unique = true),
    @Index(name = "idx_fee_receipt_number", columnList = "receipt_number", unique = true),
    @Index(name = "idx_fee_receipt_student", columnList = "student_id"),
    @Index(name = "idx_fee_receipt_date", columnList = "generated_at")
})
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class FeeReceipt {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    private Long id;

    @NotBlank(message = "Receipt number is required")
    @Size(max = 50)
    @Column(name = "receipt_number", nullable = false, unique = true)
    private String receiptNumber;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "payment_id", nullable = false, unique = true)
    private FeePayment payment;

    @NotNull(message = "Student is required")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "invoice_id")
    private FeeInvoice invoice;

    @Column(name = "generated_at", nullable = false)
    private LocalDateTime generatedAt = LocalDateTime.now();

    @Column(name = "generated_by")
    private Long generatedBy;

    @Column(name = "receipt_data", columnDefinition = "TEXT")
    private String receiptData; // JSON snapshot of receipt data

    @Column(name = "pdf_generated")
    @Builder.Default
    private Boolean pdfGenerated = false;

    @Column(name = "pdf_url", length = 500)
    private String pdfUrl;

    @Column(name = "email_sent")
    @Builder.Default
    private Boolean emailSent = false;

    @Column(name = "email_sent_at")
    private LocalDateTime emailSentAt;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
}
