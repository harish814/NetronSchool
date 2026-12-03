package com.school.backoffice.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "question_paper_questions", indexes = {
    @Index(name = "idx_qpq_paper_question", columnList = "paper_id, question_id", unique = true)
})
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class QuestionPaperQuestion {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "paper_id", nullable = false)
    private QuestionPaper questionPaper;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "section_id", nullable = false)
    private QuestionPaperSection section;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "question_id", nullable = false)
    private Question question;

    @Column(name = "question_order", nullable = false)
    private Integer questionOrder = 0;

    @DecimalMin(value = "0.1", message = "Marks must be at least 0.1")
    @Column(name = "assigned_marks", nullable = false, precision = 5, scale = 2)
    private BigDecimal assignedMarks;

    @Column(name = "is_bonus")
    @Builder.Default
    private Boolean isBonus = false;

    @Column(name = "is_compulsory")
    @Builder.Default
    private Boolean isCompulsory = false.

    // Override fields for specific paper instance
    @Column(name = "override_image_instruction", columnDefinition = "TEXT")
    private String overrideImageInstruction;

    @Column(name = "override_canvas_width")
    private Integer overrideCanvasWidth;

    @Column(name = "override_canvas_height")
    private Integer overrideCanvasHeight;

    @Column(name = "override_background_image_url", length = 500)
    private String overrideBackgroundImageUrl;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
}
