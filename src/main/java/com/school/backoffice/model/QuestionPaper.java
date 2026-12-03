package com.school.backoffice.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Entity
@Table(name = "question_papers", indexes = {
    @Index(name = "idx_qpaper_subject", columnList = "subject"),
    @Index(name = "idx_qpaper_status", columnList = "status"),
    @Index(name = "idx_qpaper_created_by", columnList = "created_by"),
    @Index(name = "idx_qpaper_exam_date", columnList = "examDate")
})
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@ToString(exclude = {"sections", "tags"})
public class QuestionPaper {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    private Long id;

    @NotBlank(message = "Paper title is required")
    @Size(max = 200)
    @Column(nullable = false)
    private String title;

    @Size(max = 2000)
    @Column(columnDefinition = "TEXT")
    private String description;

    @NotBlank(message = "Subject is required")
    @Size(max = 100)
    @Column(nullable = false)
    private String subject;

    @Size(max = 50)
    private String code;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PaperStatus status = PaperStatus.DRAFT;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PaperType type = PaperType.EXAM;

    @DecimalMin(value = "1", message = "Duration must be at least 1 minute")
    @Column(name = "duration_minutes", nullable = false)
    private Integer durationMinutes = 60;

    @DecimalMin(value = "0", message = "Total marks cannot be negative")
    @Column(name = "total_marks", precision = 7, scale = 2)
    private BigDecimal totalMarks = BigDecimal.ZERO;

    @DecimalMin(value = "0", message = "Passing marks cannot be negative")
    @Column(name = "passing_marks", precision = 7, scale = 2)
    private BigDecimal passingMarks = BigDecimal.ZERO;

    @Column(name = "negative_marking_enabled")
    @Builder.Default
    private Boolean negativeMarkingEnabled = false;

    @Column(name = "shuffle_questions")
    @Builder.Default
    private Boolean shuffleQuestions = false;

    @Column(name = "shuffle_options")
    @Builder.Default
    private Boolean shuffleOptions = false;

    @Column(name = "show_results_immediately")
    @Builder.Default
    private Boolean showResultsImmediately = false;

    @Column(name = "allow_review")
    @Builder.Default
    private Boolean allowReview = true;

    @Column(name = "max_attempts")
    @Builder.Default
    private Integer maxAttempts = 1;

    @Column(name = "exam_date")
    private LocalDateTime examDate;

    @Column(name = "exam_end_date")
    private LocalDateTime examEndDate;

    @Column(name = "instructions", columnDefinition = "TEXT")
    private String instructions;

    @OneToMany(mappedBy = "questionPaper", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("sectionOrder ASC")
    @Builder.Default
    private List<QuestionPaperSection> sections = new ArrayList<>();

    @ElementCollection
    @CollectionTable(name = "question_paper_tags", joinColumns = @JoinColumn(name = "paper_id"))
    @Column(name = "tag")
    private Set<String> tags = new HashSet<>();

    @Column(name = "version", nullable = false)
    @Builder.Default
    private Integer version = 1;

    @Column(name = "is_template")
    @Builder.Default
    private Boolean isTemplate = false;

    @Column(name = "template_id")
    private Long templateId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by", nullable = false)
    private User createdBy;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "approved_by")
    private User approvedBy;

    @Column(name = "approved_at")
    private LocalDateTime approvedAt;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column(name = "deleted_at")
    private LocalDateTime deletedAt;

    @Column(name = "deleted_by")
    private Long deletedBy;

    public enum PaperStatus {
        DRAFT, UNDER_REVIEW, APPROVED, PUBLISHED, ARCHIVED, EXPIRED
    }

    public enum PaperType {
        EXAM, QUIZ, ASSIGNMENT, PRACTICE, MOCK_TEST, SURVEY, ENTRANCE
    }
}
