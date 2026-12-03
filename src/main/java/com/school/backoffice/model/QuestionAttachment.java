package com.school.backoffice.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

@Entity
@Table(name = "question_attachments", indexes = {
    @Index(name = "idx_attachment_question", columnList = "question_id"),
    @Index(name = "idx_attachment_type", columnList = "type")
})
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class QuestionAttachment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    private Long id;

    @NotBlank
    @Size(max = 255)
    private String fileName;

    @NotBlank
    @Size(max = 500)
    private String fileUrl;

    @Size(max = 100)
    private String mimeType;

    private Long fileSize;

    @Enumerated(EnumType.STRING)
    private AttachmentType type = AttachmentType.IMAGE;

    @Column(name = "display_order")
    private Integer displayOrder = 0;

    @Column(name = "is_main_image")
    @Builder.Default
    private Boolean isMainImage = false;

    @Column(name = "alt_text", length = 500)
    private String altText; // Accessibility description

    @Column(name = "width")
    private Integer width;

    @Column(name = "height")
    private Integer height;

    @Column(name = "thumbnail_url", length = 500)
    private String thumbnailUrl;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "question_id", nullable = false)
    private Question question;

    public enum AttachmentType {
        IMAGE, AUDIO, VIDEO, DOCUMENT, CODE, DIAGRAM, OTHER
    }

    public boolean isImage() {
        return type == AttachmentType.IMAGE || 
               (mimeType != null && mimeType.startsWith("image/"));
    }

    public String getThumbnailOrOriginal() {
        return thumbnailUrl != null ? thumbnailUrl : fileUrl;
    }
}
