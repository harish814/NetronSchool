package com.school.backoffice.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "generated_question_papers", indexes = {
    @Index(name = "idx_gqp_rule", columnList = "generation_rule_id"),
    @Index(name = "idx_gqp_status", columnList = "status"),
    @Index(name = "idx_gqp_generated_by", columnList = "generated_by")
})
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class GeneratedQuestionPaper {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    private Long id;

    @NotBlank
    @Size(max = 200)
    private String title;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "generation_rule_id", nullable = false)
    private QuestionPaperGenerationRule generationRule;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "template_paper_id")
    private QuestionPaper templatePaper;

    @OneToOne(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "question_paper_id", unique = true)
    private QuestionPaper questionPaper;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private GenerationStatus status = GenerationStatus.PENDING;

    @Column(name = "total_questions")
    private Integer totalQuestions;

    @Column(name = "total_marks", precision = 7, scale = 2)
    private Double totalMarks;

    @Column(name = "generation_time_ms")
    private Long generationTimeMs;

    @Column(name = "error_message", columnDefinition = "TEXT")
    private String errorMessage;

    @Column(name = "generation_parameters", columnDefinition = "TEXT")
    private String generationParameters;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "generated_by", nullable = false)
    private User generatedBy;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "completed_at")
    private LocalDateTime completedAt;

    public enum GenerationStatus {
        PENDING, IN_PROGRESS, COMPLETED, FAILED, PARTIAL
    }
}
