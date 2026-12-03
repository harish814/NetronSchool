package com.school.backoffice.service;

import com.school.backoffice.model.QuestionPaperGenerationRule;
import com.school.backoffice.model.User;
import com.school.backoffice.repository.QuestionPaperGenerationRuleRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Validated
@Transactional
public class QuestionPaperGenerationRuleService {
    private final QuestionPaperGenerationRuleRepository ruleRepository;
    private final AuditService auditService;

    public QuestionPaperGenerationRule createRule(@Valid QuestionPaperGenerationRule rule, User currentUser) {
        rule.setCreatedBy(currentUser);
        rule.setCreatedAt(LocalDateTime.now());
        QuestionPaperGenerationRule saved = ruleRepository.save(rule);
        auditService.logAction(currentUser.getId(), "CREATE", "GenerationRule", saved.getId(), null, saved);
        return saved;
    }

    public QuestionPaperGenerationRule getRuleById(Long id) {
        return ruleRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Generation rule not found with id: " + id));
    }

    public Page<QuestionPaperGenerationRule> getAllRules(String subject, Pageable pageable) {
        if (subject != null) {
            return ruleRepository.findBySubjectAndIsActiveTrue(subject, pageable);
        }
        return ruleRepository.findAll(pageable);
    }

    public QuestionPaperGenerationRule updateRule(Long id, @Valid QuestionPaperGenerationRule ruleDetails, User currentUser) {
        QuestionPaperGenerationRule rule = getRuleById(id);
        rule.setName(ruleDetails.getName());
        rule.setDescription(ruleDetails.getDescription());
        rule.setSubject(ruleDetails.getSubject());
        rule.setTotalQuestions(ruleDetails.getTotalQuestions());
        rule.setTotalMarks(ruleDetails.getTotalMarks());
        rule.setDurationMinutes(ruleDetails.getDurationMinutes());
        rule.setDifficultyDistribution(ruleDetails.getDifficultyDistribution());
        rule.setTypeDistribution(ruleDetails.getTypeDistribution());
        rule.setTopicDistribution(ruleDetails.getTopicDistribution());
        rule.setSubTopicDistribution(ruleDetails.getSubTopicDistribution());
        rule.setAllowDuplicateQuestions(ruleDetails.getAllowDuplicateQuestions());
        rule.setPreferUnusedQuestions(ruleDetails.getPreferUnusedQuestions());
        rule.setMinSuccessRate(ruleDetails.getMinSuccessRate());
        rule.setMaxSuccessRate(ruleDetails.getMaxSuccessRate());
        rule.setRequiredTags(ruleDetails.getRequiredTags());
        rule.setExcludedTags(ruleDetails.getExcludedTags());
        rule.setIsActive(ruleDetails.getIsActive());
        rule.setUpdatedAt(LocalDateTime.now());
        
        QuestionPaperGenerationRule saved = ruleRepository.save(rule);
        auditService.logAction(currentUser.getId(), "UPDATE", "GenerationRule", id, null, saved);
        return saved;
    }

    public void deleteRule(Long id, User currentUser) {
        QuestionPaperGenerationRule rule = getRuleById(id);
        rule.setIsActive(false);
        rule.setUpdatedAt(LocalDateTime.now());
        ruleRepository.save(rule);
        auditService.logAction(currentUser.getId(), "DELETE", "GenerationRule", id, rule, null);
    }
}
