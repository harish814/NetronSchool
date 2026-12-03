package com.school.backoffice.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "questions", indexes = {
    @Index(name = "idx_question_subject", columnList = "subject"),
    @Index(name = "idx_question_topic", columnList = "topic"),
    @Index(name = "idx_question_difficulty", columnList = "difficulty"),
    @Index(name = "idx_question_type", columnList = "type"),
    @Index(name = "idx_question_status", columnList = "status"),
    @Index(name = "idx_question_created_by", columnList = "createdBy"),
    @Index(name = "idx_question_grade_level", columnList = "gradeLevel")
})
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@ToString(exclude = {"tags", "attachments"})
public class Question {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    private Long id;

    @NotBlank(message = "Question text is required")
    @Size(max = 5000, message = "Question text must be less than 5000 characters")
    @Column(name = "question_text", nullable = false, columnDefinition = "TEXT")
    private String questionText;

    @NotBlank(message = "Subject is required")
    @Size(max = 100)
    @Column(nullable = false)
    private String subject;

    @NotBlank(message = "Topic is required")
    @Size(max = 200)
    @Column(nullable = false)
    private String topic;

    @Size(max = 500)
    private String subTopic;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private QuestionType type = QuestionType.MULTIPLE_CHOICE;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private DifficultyLevel difficulty = DifficultyLevel.MEDIUM;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private QuestionStatus status = QuestionStatus.DRAFT;

    @DecimalMin(value = "0.1", message = "Marks must be at least 0.1")
    @DecimalMax(value = "100.0", message = "Marks must not exceed 100")
    @Column(nullable = false, precision = 5, scale = 2)
    private BigDecimal marks = BigDecimal.ONE;

    @DecimalMin(value = "0", message = "Negative marks cannot be negative")
    @DecimalMax(value = "100.0", message = "Negative marks must not exceed 100")
    @Column(name = "negative_marks", precision = 5, scale = 2)
    private BigDecimal negativeMarks = BigDecimal.ZERO;

    @Column(name = "estimated_time_seconds")
    private Integer estimatedTimeSeconds = 60;

    @ElementCollection
    @CollectionTable(name = "question_options", joinColumns = @JoinColumn(name = "question_id"))
    @Column(name = "option_text", columnDefinition = "TEXT")
    @OrderColumn(name = "option_order")
    private Set<String> options = new HashSet<>();

    @ElementCollection
    @CollectionTable(name = "question_correct_answers", joinColumns = @JoinColumn(name = "question_id"))
    @Column(name = "answer_text", columnDefinition = "TEXT")
    private Set<String> correctAnswers = new HashSet<>();

    @Column(name = "explanation", columnDefinition = "TEXT")
    private String explanation;

    @Column(name = "hint", columnDefinition = "TEXT")
    private String hint;

    @ElementCollection
    @CollectionTable(name = "question_tags", joinColumns = @JoinColumn(name = "question_id"))
    @Column(name = "tag")
    private Set<String> tags = new HashSet<>();

    @OneToMany(mappedBy = "question", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private Set<QuestionAttachment> attachments = new HashSet<>();

    @Column(name = "version", nullable = false)
    @Builder.Default
    private Integer version = 1;

    @Column(name = "is_active", nullable = false)
    @Builder.Default
    private Boolean isActive = true;

    @Column(name = "usage_count")
    @Builder.Default
    private Integer usageCount = 0;

    @Column(name = "success_rate", precision = 5, scale = 2)
    private BigDecimal successRate;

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

    // Kindergarten-specific fields
    @Column(name = "grade_level")
    private Integer gradeLevel; // -1 for kindergarten, 0 for pre-K, 1+ for grades

    @Column(name = "is_image_based")
    @Builder.Default
    private Boolean isImageBased = false;

    @Column(name = "image_instruction", columnDefinition = "TEXT")
    private String imageInstruction; // e.g., "Sketch the diagram", "Match the following diagrams"

    @Column(name = "answer_image_url", length = 500)
    private String answerImageUrl; // Reference image for answer key

    @Column(name = "canvas_width")
    private Integer canvasWidth = 800; // For drawing questions

    @Column(name = "canvas_height")
    private Integer canvasHeight = 600;

    @Column(name = "background_image_url", length = 500)
    private String backgroundImageUrl; // Background image for tracing/drawing

    public enum QuestionType {
        MULTIPLE_CHOICE, MULTIPLE_RESPONSE, TRUE_FALSE, FILL_IN_BLANK,
        SHORT_ANSWER, ESSAY, MATCHING, ORDERING, DRAG_DROP, CODING,
        // Kindergarten-specific types
        IMAGE_MATCHING, DIAGRAM_SKETCH, IMAGE_LABELING, PICTURE_SEQUENCING,
        COLORING, TRACING, SPOT_THE_DIFFERENCE, PATTERN_COMPLETION
    }

    public enum DifficultyLevel {
        VERY_EASY(1), EASY(2), MEDIUM(3), HARD(4), VERY_HARD(5);

        private final int level;
        DifficultyLevel(int level) { this.level = level; }
        public int getLevel() { return level; }
    }

    public enum QuestionStatus {
        DRAFT, UNDER_REVIEW, APPROVED, REJECTED, ARCHIVED
    }

    // Helper methods for kindergarten questions
    public boolean isKindergartenQuestion() {
        return gradeLevel != null && gradeLevel <= 0;
    }

    public boolean isDrawingQuestion() {
        return type == QuestionType.DIAGRAM_SKETCH || type == QuestionType.COLORING || type == QuestionType.TRACING;
    }

    public boolean isImageMatchingQuestion() {
        return type == QuestionType.IMAGE_MATCHING || type == QuestionType.PICTURE_SEQUENCING;
    }
}
