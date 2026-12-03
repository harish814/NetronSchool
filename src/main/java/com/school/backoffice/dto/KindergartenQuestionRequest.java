package com.school.backoffice.dto;

import com.school.backoffice.model.Question;
import jakarta.validation.constraints.*;
import lombok.Data;

import java.util.List;
import java.util.Set;

@Data
public class KindergartenQuestionRequest {
    @NotBlank(message = "Question text is required")
    @Size(max = 5000)
    private String questionText;

    @NotBlank(message = "Subject is required")
    @Size(max = 100)
    private String subject;

    @NotBlank(message = "Topic is required")
    @Size(max = 200)
    private String topic;

    private String subTopic;

    @NotNull(message = "Question type is required")
    private Question.QuestionType type;

    private Question.DifficultyLevel difficulty = Question.DifficultyLevel.VERY_EASY;

    @DecimalMin(value = "0.1")
    @DecimalMax(value = "100.0")
    private Double marks = 1.0;

    private Integer estimatedTimeSeconds = 120;

    private List<String> options;
    private List<String> correctAnswers;
    private String explanation;
    private String hint;
    private Set<String> tags;

    // Kindergarten-specific fields
    private Integer gradeLevel = -1; // -1 for kindergarten
    private Boolean isImageBased = true;
    private String imageInstruction; // "Sketch the diagram", "Match the pictures", etc.
    private String answerImageUrl; // Reference answer image
    private Integer canvasWidth = 800;
    private Integer canvasHeight = 600;
    private String backgroundImageUrl; // For tracing/coloring

    // Attachments
    private List<AttachmentRequest> attachments;

    @Data
    public static class AttachmentRequest {
        private String fileUrl;
        private String fileName;
        private String mimeType;
        private Long fileSize;
        private QuestionAttachment.AttachmentType type = QuestionAttachment.AttachmentType.IMAGE;
        private Integer displayOrder = 0;
        private Boolean isMainImage = false;
        private String altText;
        private Integer width;
        private Integer height;
        private String thumbnailUrl;
    }
}
