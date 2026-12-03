package com.school.backoffice.controller;

import com.school.backoffice.model.Question;
import com.school.backoffice.model.User;
import com.school.backoffice.security.CurrentUser;
import com.school.backoffice.service.QuestionService;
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

import java.util.List;
import java.util.Set;

@RestController
@RequestMapping("/api/questions")
@RequiredArgsConstructor
@Validated
@CrossOrigin(origins = "*")
public class QuestionController {
    private final QuestionService questionService;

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
            @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(questionService.searchQuestions(subject, status, topic, difficulty, type, tags, minMarks, maxMarks, searchText, pageable));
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
}
