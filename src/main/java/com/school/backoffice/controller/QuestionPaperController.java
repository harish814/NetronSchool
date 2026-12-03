package com.school.backoffice.controller;

import com.school.backoffice.model.QuestionPaper;
import com.school.backoffice.model.QuestionPaperSection;
import com.school.backoffice.model.QuestionPaperQuestion;
import com.school.backoffice.model.Question;
import com.school.backoffice.model.User;
import com.school.backoffice.security.CurrentUser;
import com.school.backoffice.service.QuestionPaperService;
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

@RestController
@RequestMapping("/api/question-papers")
@RequiredArgsConstructor
@Validated
@CrossOrigin(origins = "*")
public class QuestionPaperController {
    private final QuestionPaperService paperService;
    private final QuestionService questionService;

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public ResponseEntity<QuestionPaper> createPaper(@Valid @RequestBody QuestionPaper paper, @CurrentUser User currentUser) {
        QuestionPaper created = paperService.createPaper(paper, currentUser);
        return new ResponseEntity<>(created, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER', 'STAFF')")
    public ResponseEntity<QuestionPaper> getPaperById(@PathVariable Long id) {
        return ResponseEntity.ok(paperService.getPaperById(id));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER', 'STAFF')")
    public ResponseEntity<Page<QuestionPaper>> getAllPapers(
            @PageableDefault(size = 20, sort = "createdAt") Pageable pageable) {
        return ResponseEntity.ok(paperService.getAllPapers(pageable));
    }

    @GetMapping("/search")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER', 'STAFF')")
    public ResponseEntity<Page<QuestionPaper>> searchPapers(
            @RequestParam(required = false) String subject,
            @RequestParam(required = false) List<QuestionPaper.PaperStatus> statuses,
            @RequestParam(required = false) QuestionPaper.PaperType type,
            @RequestParam(required = false) String searchText,
            @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(paperService.searchPapers(subject, statuses, type, searchText, pageable));
    }

    @GetMapping("/templates")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER', 'STAFF')")
    public ResponseEntity<List<QuestionPaper>> getTemplates(@RequestParam(required = false) String subject) {
        return ResponseEntity.ok(paperService.getTemplates(subject));
    }

    @GetMapping("/active")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER', 'STAFF', 'STUDENT')")
    public ResponseEntity<List<QuestionPaper>> getActivePapers() {
        return ResponseEntity.ok(paperService.getActivePapers());
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public ResponseEntity<QuestionPaper> updatePaper(@PathVariable Long id, @Valid @RequestBody QuestionPaper paperDetails, @CurrentUser User currentUser) {
        QuestionPaper updated = paperService.updatePaper(id, paperDetails, currentUser);
        return ResponseEntity.ok(updated);
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public ResponseEntity<QuestionPaper> updatePaperStatus(@PathVariable Long id, @RequestParam QuestionPaper.PaperStatus status, @CurrentUser User currentUser) {
        QuestionPaper updated = paperService.updatePaperStatus(id, status, currentUser);
        return ResponseEntity.ok(updated);
    }

    @PostMapping("/{paperId}/sections")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public ResponseEntity<QuestionPaperSection> addSection(@PathVariable Long paperId, @Valid @RequestBody QuestionPaperSection section, @CurrentUser User currentUser) {
        QuestionPaperSection created = paperService.addSection(paperId, section, currentUser);
        return new ResponseEntity<>(created, HttpStatus.CREATED);
    }

    @PostMapping("/{paperId}/sections/{sectionId}/questions")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public ResponseEntity<QuestionPaperQuestion> addQuestionToSection(
            @PathVariable Long paperId,
            @PathVariable Long sectionId,
            @RequestParam Long questionId,
            @RequestParam(required = false) Double assignedMarks,
            @RequestParam(required = false) Integer questionOrder,
            @CurrentUser User currentUser) {
        QuestionPaperQuestion created = paperService.addQuestionToSection(paperId, sectionId, questionId, assignedMarks, questionOrder, currentUser);
        return new ResponseEntity<>(created, HttpStatus.CREATED);
    }

    @DeleteMapping("/{paperId}/questions/{questionPaperQuestionId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public ResponseEntity<Void> removeQuestionFromPaper(@PathVariable Long paperId, @PathVariable Long questionPaperQuestionId, @CurrentUser User currentUser) {
        paperService.removeQuestionFromPaper(paperId, questionPaperQuestionId, currentUser);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{paperId}/questions/reorder")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public ResponseEntity<Void> reorderQuestions(@PathVariable Long paperId, @RequestBody List<Long> questionIdsInOrder, @CurrentUser User currentUser) {
        paperService.reorderQuestions(paperId, questionIdsInOrder, currentUser);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{paperId}/clone")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public ResponseEntity<QuestionPaper> clonePaper(@PathVariable Long paperId, @CurrentUser User currentUser) {
        QuestionPaper cloned = paperService.clonePaper(paperId, currentUser);
        return new ResponseEntity<>(cloned, HttpStatus.CREATED);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deletePaper(@PathVariable Long id, @CurrentUser User currentUser) {
        paperService.deletePaper(id, currentUser);
        return ResponseEntity.noContent().build();
    }
}
