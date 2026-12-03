package com.school.backoffice.service;

import com.school.backoffice.audit.AuditService;
import com.school.backoffice.model.Question;
import com.school.backoffice.model.QuestionAttachment;
import com.school.backoffice.model.User;
import com.school.backoffice.repository.QuestionAttachmentRepository;
import com.school.backoffice.repository.QuestionRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class QuestionAttachmentService {
    private final QuestionAttachmentRepository attachmentRepository;
    private final QuestionRepository questionRepository;
    private final FileStorageService fileStorageService;
    private final AuditService auditService;

    public QuestionAttachment uploadAttachment(Long questionId, MultipartFile file, String altText, 
                                                Boolean isMainImage, Integer displayOrder, User currentUser) throws IOException {
        Question question = questionRepository.findById(questionId)
                .orElseThrow(() -> new EntityNotFoundException("Question not found with id: " + questionId));

        // Validate file
        validateImageFile(file);

        // Upload file
        String fileUrl = fileStorageService.storeFile(file, "questions/" + questionId);
        String thumbnailUrl = null;
        Integer width = null;
        Integer height = null;

        if (isImageFile(file)) {
            thumbnailUrl = fileStorageService.generateThumbnail(fileUrl, 200, 200);
            // In real implementation, extract dimensions from image
        }

        // If this is set as main image, unset others
        if (Boolean.TRUE.equals(isMainImage)) {
            attachmentRepository.unsetMainImageForQuestion(questionId);
        }

        QuestionAttachment attachment = QuestionAttachment.builder()
                .fileName(file.getOriginalFilename())
                .fileUrl(fileUrl)
                .mimeType(file.getContentType())
                .fileSize(file.getSize())
                .type(determineAttachmentType(file))
                .displayOrder(displayOrder)
                .isMainImage(isMainImage != null ? isMainImage : false)
                .altText(altText)
                .width(width)
                .height(height)
                .thumbnailUrl(thumbnailUrl)
                .question(question)
                .build();

        QuestionAttachment saved = attachmentRepository.save(attachment);
        
        // Update question's isImageBased flag
        if (attachment.isImage()) {
            question.setIsImageBased(true);
            questionRepository.save(question);
        }

        auditService.logAction(currentUser.getId(), "UPLOAD_ATTACHMENT", "Question", questionId, null, saved);
        return saved;
    }

    public List<QuestionAttachment> uploadMultipleAttachments(Long questionId, List<MultipartFile> files, 
                                                               List<String> altTexts, User currentUser) throws IOException {
        return files.stream()
                .map(file -> {
                    try {
                        int index = files.indexOf(file);
                        String altText = (altTexts != null && index < altTexts.size()) ? altTexts.get(index) : null;
                        return uploadAttachment(questionId, file, altText, index == 0, index, currentUser);
                    } catch (IOException e) {
                        throw new RuntimeException("Failed to upload file: " + file.getOriginalFilename(), e);
                    }
                })
                .toList();
    }

    public List<QuestionAttachment> getAttachmentsByQuestion(Long questionId) {
        return attachmentRepository.findByQuestionIdOrderByDisplayOrderAsc(questionId);
    }

    public QuestionAttachment updateAttachment(Long questionId, Long attachmentId, String altText, 
                                                Boolean isMainImage, Integer displayOrder, User currentUser) {
        QuestionAttachment attachment = attachmentRepository.findById(attachmentId)
                .orElseThrow(() -> new EntityNotFoundException("Attachment not found with id: " + attachmentId));

        if (!attachment.getQuestion().getId().equals(questionId)) {
            throw new IllegalArgumentException("Attachment does not belong to this question");
        }

        if (altText != null) {
            attachment.setAltText(altText);
        }
        if (isMainImage != null) {
            if (isMainImage) {
                attachmentRepository.unsetMainImageForQuestion(questionId);
            }
            attachment.setIsMainImage(isMainImage);
        }
        if (displayOrder != null) {
            attachment.setDisplayOrder(displayOrder);
        }

        QuestionAttachment saved = attachmentRepository.save(attachment);
        auditService.logAction(currentUser.getId(), "UPDATE_ATTACHMENT", "Question", questionId, attachment, saved);
        return saved;
    }

    public void deleteAttachment(Long questionId, Long attachmentId, User currentUser) {
        QuestionAttachment attachment = attachmentRepository.findById(attachmentId)
                .orElseThrow(() -> new EntityNotFoundException("Attachment not found with id: " + attachmentId));

        if (!attachment.getQuestion().getId().equals(questionId)) {
            throw new IllegalArgumentException("Attachment does not belong to this question");
        }

        // Delete file from storage
        fileStorageService.deleteFile(attachment.getFileUrl());
        if (attachment.getThumbnailUrl() != null) {
            fileStorageService.deleteFile(attachment.getThumbnailUrl());
        }

        attachmentRepository.delete(attachment);
        
        // Check if question still has images
        boolean hasImages = attachmentRepository.existsByQuestionIdAndType(questionId, QuestionAttachment.AttachmentType.IMAGE);
        if (!hasImages) {
            Question question = questionRepository.findById(questionId).orElse(null);
            if (question != null) {
                question.setIsImageBased(false);
                questionRepository.save(question);
            }
        }

        auditService.logAction(currentUser.getId(), "DELETE_ATTACHMENT", "Question", questionId, attachment, null);
    }

    public void reorderAttachments(Long questionId, List<Long> attachmentIdsInOrder, User currentUser) {
        for (int i = 0; i < attachmentIdsInOrder.size(); i++) {
            QuestionAttachment attachment = attachmentRepository.findById(attachmentIdsInOrder.get(i))
                    .orElseThrow(() -> new EntityNotFoundException("Attachment not found with id: " + attachmentIdsInOrder.get(i)));
            attachment.setDisplayOrder(i);
            attachmentRepository.save(attachment);
        }
        auditService.logAction(currentUser.getId(), "REORDER_ATTACHMENTS", "Question", questionId, null, attachmentIdsInOrder);
    }

    private void validateImageFile(MultipartFile file) {
        if (file.isEmpty()) {
            throw new IllegalArgumentException("File is empty");
        }
        if (file.getSize() > 10 * 1024 * 1024) { // 10MB
            throw new IllegalArgumentException("File size exceeds 10MB limit");
        }
        String contentType = file.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            throw new IllegalArgumentException("Only image files are allowed");
        }
    }

    private boolean isImageFile(MultipartFile file) {
        String contentType = file.getContentType();
        return contentType != null && contentType.startsWith("image/");
    }

    private QuestionAttachment.AttachmentType determineAttachmentType(MultipartFile file) {
        String contentType = file.getContentType();
        if (contentType == null) return QuestionAttachment.AttachmentType.OTHER;
        if (contentType.startsWith("image/")) return QuestionAttachment.AttachmentType.IMAGE;
        if (contentType.startsWith("audio/")) return QuestionAttachment.AttachmentType.AUDIO;
        if (contentType.startsWith("video/")) return QuestionAttachment.AttachmentType.VIDEO;
        if (contentType.equals("application/pdf")) return QuestionAttachment.AttachmentType.DOCUMENT;
        return QuestionAttachment.AttachmentType.OTHER;
    }
}
