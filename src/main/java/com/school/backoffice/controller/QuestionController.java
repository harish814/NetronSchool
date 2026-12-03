package com.school.backoffice.controller;

import com.school.backoffice.dto.KindergartenQuestionRequest;
import com.school.backoffice.model.Question;
import com.school.backoffice.model.QuestionAttachment;
import com.school.backoffice.model.User;
import com.school.backoffice.security.CurrentUser;
import com.school.backoffice.service.QuestionService;
import com.school.backoffice.service.QuestionAttachmentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Set;

@RestController
@RequestMapping("/api/questions")
@RequiredArgsConstructor
@Validated
@CrossOrigin(origins = "*")
public class QuestionController {
    private final QuestionService questionService;
    private final QuestionAttachmentService attachmentService;

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public ResponseEntity<Question> createQuestion(@Valid @RequestBody Question question, @CurrentUser User currentUser) {
        Question created = questionService.createQuestion(question, currentUser);
        return new ResponseEntity<>(created, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER', 'STAFF')")
    public ResponseEntity<Question> getQuestionById(@PathVariable Long id) {
        return ResponseEntity.ok(questionService.getQuestionById(id));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER', 'STAFF')")
    public ResponseEntity<Page<Question>> getAllQuestions(
            @PageableDefault(size = 20, sort = "createdAt") Pageable pageable) {
        return ResponseEntity.ok(questionService.getAllQuestions(pageable));
    }

    @GetMapping("/subject/{subject}")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER', 'STAFF')")
    public ResponseEntity<Page<Question>> getQuestionsBySubject(
            @PathVariable String subject,
            @RequestParam Question.QuestionStatus status,
            @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(questionService.getQuestionsBySubjectAndStatus(subject, status, pageable));
    }

    @GetMapping("/search")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER', 'STAFF')")
    public ResponseEntity<Page<Question>> searchQuestions(
            @RequestParam String subject,
            @RequestParam Question.QuestionStatus status,
            @RequestParam(required = false) String topic,
            @RequestParam(required = false) Question.DifficultyLevel difficulty,
            @RequestParam(required = false) Question.QuestionType type,
            @RequestParam(required = false) Set<String> tags,
            @RequestParam(required = false) Double minMarks,
            @RequestParam(required = false) Double maxMarks,
            @RequestParam(required = false) String searchText,
            @RequestParam(required = false) Integer gradeLevel,
            @RequestParam(required = false) Boolean isImageBased,
            @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(questionService.searchQuestions(subject, status, topic, difficulty, type, tags, minMarks, maxMarks, searchText, gradeLevel, isImageBased, pageable));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public ResponseEntity<Question> updateQuestion(@PathVariable Long id, @Valid @RequestBody Question questionDetails, @CurrentUser User currentUser) {
        Question updated = questionService.updateQuestion(id, questionDetails, currentUser);
        return ResponseEntity.ok(updated);
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public ResponseEntity<Question> updateQuestionStatus(@PathVariable Long id, @RequestParam Question.QuestionStatus status, @CurrentUser User currentUser) {
        Question updated = questionService.updateQuestionStatus(id, status, currentUser);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteQuestion(@PathVariable Long id, @CurrentUser User currentUser) {
        questionService.deleteQuestion(id, currentUser);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/{id}/hard")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> hardDeleteQuestion(@PathVariable Long id, @CurrentUser User currentUser) {
        questionService.hardDeleteQuestion(id, currentUser);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/for-paper-generation")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public ResponseEntity<List<Question>> getQuestionsForPaperGeneration(
            @RequestParam String subject,
            @RequestParam Question.QuestionStatus status,
            @RequestParam(required = false) String topic,
            @RequestParam(required = false) Question.DifficultyLevel difficulty,
            @RequestParam(required = false) Question.QuestionType type,
            @RequestParam(defaultValue = "50") int limit) {
        return ResponseEntity.ok(questionService.getQuestionsForPaperGeneration(subject, status, topic, difficulty, type, limit));
    }

    // Image/Attachment endpoints for kindergarten questions
    @PostMapping("/{questionId}/attachments")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public ResponseEntity<QuestionAttachment> uploadAttachment(
            @PathVariable Long questionId,
            @RequestParam("file") MultipartFile file,
            @RequestParam(required = false) String altText,
            @RequestParam(defaultValue = "false") Boolean isMainImage,
            @RequestParam(defaultValue = "0") Integer displayOrder,
            @CurrentUser User currentUser) throws IOException {
        QuestionAttachment attachment = attachmentService.uploadAttachment(questionId, file, altText, isMainImage, displayOrder, currentUser);
        return new ResponseEntity<>(attachment, HttpStatus.CREATED);
    }

    @PostMapping("/{questionId}/attachments/multiple")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public ResponseEntity<List<QuestionAttachment>> uploadMultipleAttachments(
            @PathVariable Long questionId,
            @RequestParam("files") List<MultipartFile> files,
            @RequestParam(required = false) List<String> altTexts,
            @CurrentUser User currentUser) throws IOException {
        List<QuestionAttachment> attachments = attachmentService.uploadMultipleAttachments(questionId, files, altTexts, currentUser);
        return new ResponseEntity<>(attachments, HttpStatus.CREATED);
    }

    @GetMapping("/{questionId}/attachments")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER', 'STAFF')")
    public ResponseEntity<List<QuestionAttachment>> getAttachments(@PathVariable Long questionId) {
        return ResponseEntity.ok(attachmentService.getAttachmentsByQuestion(questionId));
    }

    @DeleteMapping("/{questionId}/attachments/{attachmentId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public ResponseEntity<Void> deleteAttachment(@PathVariable Long questionId, @PathVariable Long attachmentId, @CurrentUser User currentUser) {
        attachmentService.deleteAttachment(questionId, attachmentId, currentUser);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{questionId}/attachments/{attachmentId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public ResponseEntity<QuestionAttachment> updateAttachment(
            @PathVariable Long questionId,
            @PathVariable Long attachmentId,
            @RequestParam(required = false) String altText,
            @RequestParam(required = false) Boolean isMainImage,
            @RequestParam(required = false) Integer displayOrder,
            @CurrentUser User currentUser) {
        QuestionAttachment updated = attachmentService.updateAttachment(questionId, attachmentId, altText, isMainImage, displayOrder, currentUser);
        return ResponseEntity.ok(updated);
    }

    @PostMapping("/{questionId}/attachments/reorder")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public ResponseEntity<Void> reorderAttachments(@PathVariable Long questionId, @RequestBody List<Long> attachmentIdsInOrder, @CurrentUser User currentUser) {
        attachmentService.reorderAttachments(questionId, attachmentIdsInOrder, currentUser);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/kindergarten")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public ResponseEntity<Question> createKindergartenQuestion(@Valid @RequestBody KindergartenQuestionRequest request, @CurrentUser User currentUser) {
        Question question = convertToQuestion(request);
        Question created = questionService.createQuestion(question, currentUser);
        return new ResponseEntity<>(created, HttpStatus.CREATED);
    }

    private Question convertToQuestion(KindergartenQuestionRequest request) {
        return Question.builder()
                .questionText(request.getQuestionText())
                .subject(request.getSubject())
                .topic(request.getTopic())
                .subTopic(request.getSubTopic())
                .type(request.getType())
                .difficulty(request.getDifficulty())
                .marks(request.getMarks())
                .estimatedTimeSeconds(request.getEstimatedTimeSeconds())
                .options(new HashSet<>(request.getOptions() != null ? request.getOptions() : List.of()))
                .correctAnswers(new HashSet<>(request.getCorrectAnswers() != null ? request.getCorrectAnswers() : List.of()))
                .explanation(request.getExplanation())
                .hint(request.getHint())
                .tags(request.getTags() != null ? request.getTags() : Set.of())
                .gradeLevel(request.getGradeLevel())
                .isImageBased(request.getIsImageBased())
                .imageInstruction(request.getImageInstruction())
                .answerImageUrl(request.getAnswerImageUrl())
                .canvasWidth(request.getCanvasWidth())
                .canvasHeight(request.getCanvasHeight())
                .backgroundImageUrl(request.getBackgroundImageUrl())
                .build();
    }
}
