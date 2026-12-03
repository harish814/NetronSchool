package com.school.backoffice.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "fee_components", indexes = {
    @Index(name = "idx_fee_component_structure", columnList = "fee_structure_id"),
    @Index(name = "idx_fee_component_type", columnList = "type")
})
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class FeeComponent {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    private Long id;

    @NotBlank(message = "Component name is required")
    @Size(max = 100)
    @Column(nullable = false)
    private String name;

    @Size(max = 500)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private FeeComponentType type = FeeComponentType.TUITION;

    @NotNull(message = "Amount is required")
    @DecimalMin(value = "0.0", inclusive = false, message = "Amount must be greater than 0")
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Frequency frequency = Frequency.MONTHLY;

    @Column(name = "is_mandatory")
    @Builder.Default
    private Boolean isMandatory = true;

    @Column(name = "is_refundable")
    @Builder.Default
    private Boolean isRefundable = false;

    @Column(name = "display_order")
    @Builder.Default
    private Integer displayOrder = 0;

    @Column(name = "due_day_of_month")
    private Integer dueDayOfMonth; // 1-31, for monthly/quarterly

    @Column(name = "grace_period_days")
    @Builder.Default
    private Integer gracePeriodDays = 0;

    @Column(name = "late_fee_percentage", precision = 5, scale = 2)
    private BigDecimal lateFeePercentage;

    @Column(name = "late_fee_fixed_amount", precision = 12, scale = 2)
    private BigDecimal lateFeeFixedAmount;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "fee_structure_id", nullable = false)
    private FeeStructure feeStructure;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    public enum FeeComponentType {
        TUITION, ADMISSION, EXAMINATION, LIBRARY, LABORATORY, SPORTS,
        TRANSPORT, HOSTEL, UNIFORM, BOOKS, ACTIVITY, DEVELOPMENT,
        CAUTION_DEPOSIT, OTHER
    }

    public enum Frequency {
        ONE_TIME, MONTHLY, QUARTERLY, HALF_YEARLY, YEARLY, PER_SEMESTER
    }

    public int getInstallmentsPerYear() {
        return switch (frequency) {
            case ONE_TIME -> 1;
            case MONTHLY -> 12;
            case QUARTERLY -> 4;
            case HALF_YEARLY -> 2;
            case YEARLY -> 1;
            case PER_SEMESTER -> 2;
        };
    }
}
