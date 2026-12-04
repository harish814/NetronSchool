package com.school.backoffice.entity;

import jakarta.persistence.*;
import lombok.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "questions")
@EntityListeners(AuditingEntityListener.class)
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Question {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "question_text", nullable = false, columnDefinition = "TEXT")
    private String questionText;

    @Enumerated(EnumType.STRING)
    @Column(name = "question_type", nullable = false)
    private QuestionType questionType;

    @Column(name = "marks", nullable = false)
    private Integer marks = 1;

    @Column(name = "order_index")
    private Integer orderIndex = 0;

    @Column(name = "options", columnDefinition = "TEXT")
    private String options; // JSON array for MCQ options

    @Column(name = "correct_answer", columnDefinition = "TEXT")
    private String correctAnswer;

    @Column(name = "explanation", columnDefinition = "TEXT")
    private String explanation;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "question_paper_id", nullable = false)
    private QuestionPaper questionPaper;

    @OneToMany(mappedBy = "question", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private Set<QuestionImage> images = new HashSet<>();

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @LastModifiedDate
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    public enum QuestionType {
        MULTIPLE_CHOICE("Multiple Choice"),
        TRUE_FALSE("True/False"),
        SHORT_ANSWER("Short Answer"),
        ESSAY("Essay"),
        MATCH_THE_FOLLOWING("Match the Following"),
        FILL_IN_THE_BLANKS("Fill in the Blanks"),
        COLOR_THE_IMAGE("Color the Image"),
        LABEL_THE_DIAGRAM("Label the Diagram"),
        COMPLETE_THE_PATTERN("Complete the Pattern"),
        CUSTOM("Custom");

        private final String displayName;

        QuestionType(String displayName) {
            this.displayName = displayName;
        }

        public String getDisplayName() {
            return displayName;
        }
    }

    public void addImage(QuestionImage image) {
        images.add(image);
        image.setQuestion(this);
    }

    public void removeImage(QuestionImage image) {
        images.remove(image);
        image.setQuestion(null);
    }

    public boolean hasImages() {
        return images != null && !images.isEmpty();
    }
}
