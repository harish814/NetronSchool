package com.school.backoffice.controller;

import com.school.backoffice.model.GeneratedQuestionPaper;
import com.school.backoffice.model.QuestionPaperGenerationRule;
import com.school.backoffice.model.User;
import com.school.backoffice.security.CurrentUser;
import com.school.backoffice.service.QuestionPaperGenerationService;
import com.school.backoffice.service.QuestionPaperGenerationRuleService;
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

import java.util.Map;

@RestController
@RequestMapping("/api/question-paper-generation")
@RequiredArgsConstructor
@Validated
@CrossOrigin(origins = "*")
public class QuestionPaperGenerationController {
    private final QuestionPaperGenerationService generationService;
    private final QuestionPaperGenerationRuleService ruleService;

    @PostMapping("/rules")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public ResponseEntity<QuestionPaperGenerationRule> createRule(@Valid @RequestBody QuestionPaperGenerationRule rule, @CurrentUser User currentUser) {
        QuestionPaperGenerationRule created = ruleService.createRule(rule, currentUser);
        return new ResponseEntity<>(created, HttpStatus.CREATED);
    }

    @GetMapping("/rules/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER', 'STAFF')")
    public ResponseEntity<QuestionPaperGenerationRule> getRuleById(@PathVariable Long id) {
        return ResponseEntity.ok(ruleService.getRuleById(id));
    }

    @GetMapping("/rules")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER', 'STAFF')")
    public ResponseEntity<Page<QuestionPaperGenerationRule>> getAllRules(
            @RequestParam(required = false) String subject,
            @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(ruleService.getAllRules(subject, pageable));
    }

    @PutMapping("/rules/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public ResponseEntity<QuestionPaperGenerationRule> updateRule(@PathVariable Long id, @Valid @RequestBody QuestionPaperGenerationRule ruleDetails, @CurrentUser User currentUser) {
        QuestionPaperGenerationRule updated = ruleService.updateRule(id, ruleDetails, currentUser);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/rules/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteRule(@PathVariable Long id, @CurrentUser User currentUser) {
        ruleService.deleteRule(id, currentUser);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/generate")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public ResponseEntity<GeneratedQuestionPaper> generatePaper(@RequestParam Long ruleId, @RequestBody(required = false) Map<String, Object> parameters, @CurrentUser User currentUser) {
        GeneratedQuestionPaper generated = generationService.generatePaper(ruleId, currentUser, parameters != null ? parameters : Map.of());
        return new ResponseEntity<>(generated, HttpStatus.CREATED);
    }

    @PostMapping("/generate-from-template")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER')")
    public ResponseEntity<GeneratedQuestionPaper> generateFromTemplate(@RequestParam Long templateId, @RequestParam Long ruleId, @CurrentUser User currentUser) {
        GeneratedQuestionPaper generated = generationService.generatePaperFromTemplate(templateId, ruleId, currentUser);
        return new ResponseEntity<>(generated, HttpStatus.CREATED);
    }

    @GetMapping("/generated")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER', 'STAFF')")
    public ResponseEntity<Page<GeneratedQuestionPaper>> getGeneratedPapers(
            @RequestParam(required = false) Long ruleId,
            @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(generationService.getGeneratedPapers(ruleId, pageable));
    }

    @GetMapping("/generated/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER', 'STAFF')")
    public ResponseEntity<GeneratedQuestionPaper> getGeneratedPaperById(@PathVariable Long id) {
        return ResponseEntity.ok(generationService.getGeneratedPaperById(id));
    }
}
