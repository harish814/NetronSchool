package com.school.backoffice.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "question_paper_generation_rules")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class QuestionPaperGenerationRule {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    private Long id;

    @NotBlank(message = "Rule name is required")
    @Size(max = 100)
    @Column(nullable = false, unique = true)
    private String name;

    @Size(max = 500)
    private String description;

    @NotBlank(message = "Subject is required")
    @Size(max = 100)
    @Column(nullable = false)
    private String subject;

    @Column(name = "total_questions")
    private Integer totalQuestions;

    @Column(name = "total_marks", precision = 7, scale = 2)
    private Double totalMarks;

    @Column(name = "duration_minutes")
    private Integer durationMinutes;

    @ElementCollection
    @CollectionTable(name = "rule_difficulty_distribution", joinColumns = @JoinColumn(name = "rule_id"))
    @MapKeyColumn(name = "difficulty")
    @Column(name = "percentage")
    @Builder.Default
    private java.util.Map<Question.DifficultyLevel, Integer> difficultyDistribution = new java.util.HashMap<>();

    @ElementCollection
    @CollectionTable(name = "rule_type_distribution", joinColumns = @JoinColumn(name = "rule_id"))
    @MapKeyColumn(name = "type")
    @Column(name = "percentage")
    @Builder.Default
    private java.util.Map<Question.QuestionType, Integer> typeDistribution = new java.util.HashMap<>();

    @ElementCollection
    @CollectionTable(name = "rule_topic_distribution", joinColumns = @JoinColumn(name = "rule_id"))
    @MapKeyColumn(name = "topic")
    @Column(name = "percentage")
    @Builder.Default
    private java.util.Map<String, Integer> topicDistribution = new java.util.HashMap<>();

    @ElementCollection
    @CollectionTable(name = "rule_subtopic_distribution", joinColumns = @JoinColumn(name = "rule_id"))
    @MapKeyColumn(name = "sub_topic")
    @Column(name = "percentage")
    @Builder.Default
    private java.util.Map<String, Integer> subTopicDistribution = new java.util.HashMap<>();

    @Column(name = "allow_duplicate_questions")
    @Builder.Default
    private Boolean allowDuplicateQuestions = false;

    @Column(name = "prefer_unused_questions")
    @Builder.Default
    private Boolean preferUnusedQuestions = true;

    @Column(name = "min_success_rate")
    private Double minSuccessRate;

    @Column(name = "max_success_rate")
    private Double maxSuccessRate;

    @ElementCollection
    @CollectionTable(name = "rule_required_tags", joinColumns = @JoinColumn(name = "rule_id"))
    @Column(name = "tag")
    private Set<String> requiredTags = new HashSet<>();

    @ElementCollection
    @CollectionTable(name = "rule_excluded_tags", joinColumns = @JoinColumn(name = "rule_id"))
    @Column(name = "tag")
    private Set<String> excludedTags = new HashSet<>();

    @Column(name = "is_active")
    @Builder.Default
    private Boolean isActive = true;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by", nullable = false)
    private User createdBy;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}
