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
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "fee_structures", indexes = {
    @Index(name = "idx_fee_structure_name", columnList = "name"),
    @Index(name = "idx_fee_structure_class", columnList = "class_id"),
    @Index(name = "idx_fee_structure_academic_year", columnList = "academicYear"),
    @Index(name = "idx_fee_structure_active", columnList = "isActive")
})
@EntityListeners(AuditingEntityListener.class)
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class FeeStructure {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    private Long id;

    @NotBlank
    @Column(nullable = false, length = 100)
    private String name;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "class_id", nullable = false)
    private Clazz classEntity;

    @NotBlank
    @Column(name = "academic_year", nullable = false, length = 20)
    private String academicYear;

    @PositiveOrZero
    @Column(name = "total_amount", precision = 10, scale = 2)
    private BigDecimal totalAmount;

    @Column(name = "is_active")
    @Builder.Default
    private Boolean isActive = true;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    @Builder.Default
    private FeeStructureStatus status = FeeStructureStatus.DRAFT;

    @Column(name = "applicable_from")
    private LocalDateTime applicableFrom;

    @Column(name = "applicable_to")
    private LocalDateTime applicableTo;

    @OneToMany(mappedBy = "feeStructure", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<FeeStructureItem> items = new ArrayList<>();

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    public void calculateTotal() {
        this.totalAmount = items.stream()
            .map(FeeStructureItem::getAmount)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public enum FeeStructureStatus {
        DRAFT, ACTIVE, INARCHIVED, EXPIRED
    }
}
