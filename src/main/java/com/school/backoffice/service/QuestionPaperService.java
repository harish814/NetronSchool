package com.school.backoffice.service;

import com.school.backoffice.audit.AuditService;
import com.school.backoffice.model.*;
import com.school.backoffice.model.User;
import com.school.backoffice.repository.*;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Validated
@Transactional
public class QuestionPaperService {
    private final QuestionPaperRepository paperRepository;
    private final QuestionPaperSectionRepository sectionRepository;
    private final QuestionPaperQuestionRepository questionPaperQuestionRepository;
    private final QuestionRepository questionRepository;
    private final AuditService auditService;

    public QuestionPaper createPaper(@Valid QuestionPaper paper, User currentUser) {
        paper.setCreatedBy(currentUser);
        paper.setVersion(1);
        paper.setCreatedAt(LocalDateTime.now());
        if (paper.getCode() == null) {
            paper.setCode(generatePaperCode(paper.getSubject()));
        }
        QuestionPaper saved = paperRepository.save(paper);
        auditService.logAction(currentUser.getId(), "CREATE", "QuestionPaper", saved.getId(), null, saved);
        return saved;
    }

    @Cacheable(value = "questionPapers", key = "#id")
    public QuestionPaper getPaperById(Long id) {
        return paperRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Question paper not found with id: " + id));
    }

    public Page<QuestionPaper> getAllPapers(Pageable pageable) {
        return paperRepository.findAll(pageable);
    }

    public Page<QuestionPaper> searchPapers(String subject, List<QuestionPaper.PaperStatus> statuses,
                                            QuestionPaper.PaperType type, String searchText, Pageable pageable) {
        return paperRepository.searchPapers(subject, statuses, type, searchText, pageable);
    }

    @CacheEvict(value = "questionPapers", key = "#id")
    public QuestionPaper updatePaper(Long id, @Valid QuestionPaper paperDetails, User currentUser) {
        QuestionPaper paper = getPaperById(id);
        QuestionPaper oldPaper = clonePaper(paper);
        
        paper.setTitle(paperDetails.getTitle());
        paper.setDescription(paperDetails.getDescription());
        paper.setSubject(paperDetails.getSubject());
        paper.setType(paperDetails.getType());
        paper.setDurationMinutes(paperDetails.getDurationMinutes());
        paper.setNegativeMarkingEnabled(paperDetails.getNegativeMarkingEnabled());
        paper.setShuffleQuestions(paperDetails.getShuffleQuestions());
        paper.setShuffleOptions(paperDetails.getShuffleOptions());
        paper.setShowResultsImmediately(paperDetails.getShowResultsImmediately());
        paper.setAllowReview(paperDetails.getAllowReview());
        paper.setMaxAttempts(paperDetails.getMaxAttempts());
        paper.setExamDate(paperDetails.getExamDate());
        paper.setExamEndDate(paperDetails.getExamEndDate());
        paper.setInstructions(paperDetails.getInstructions());
        paper.setTags(paperDetails.getTags());
        paper.setVersion(paper.getVersion() + 1);
        paper.setUpdatedAt(LocalDateTime.now());
        
        QuestionPaper saved = paperRepository.save(paper);
        auditService.logAction(currentUser.getId(), "UPDATE", "QuestionPaper", id, oldPaper, saved);
        return saved;
    }

    @CacheEvict(value = "questionPapers", key = "#id")
    public QuestionPaper updatePaperStatus(Long id, QuestionPaper.PaperStatus status, User currentUser) {
        QuestionPaper paper = getPaperById(id);
        QuestionPaper.PaperStatus oldStatus = paper.getStatus();
        paper.setStatus(status);
        paper.setUpdatedAt(LocalDateTime.now());
        
        if (status == QuestionPaper.PaperStatus.APPROVED || status == QuestionPaper.PaperStatus.PUBLISHED) {
            paper.setApprovedBy(currentUser);
            paper.setApprovedAt(LocalDateTime.now());
        }
        
        QuestionPaper saved = paperRepository.save(paper);
        auditService.logAction(currentUser.getId(), "STATUS_CHANGE", "QuestionPaper", id,
                "Status: " + oldStatus, "Status: " + status);
        return saved;
    }

    public QuestionPaperSection addSection(Long paperId, QuestionPaperSection section, User currentUser) {
        QuestionPaper paper = getPaperById(paperId);
        section.setQuestionPaper(paper);
        section.setCreatedAt(LocalDateTime.now());
        if (section.getSectionOrder() == 0) {
            section.setSectionOrder(paper.getSections().size() + 1);
        }
        QuestionPaperSection saved = sectionRepository.save(section);
        paper.getSections().add(saved);
        recalculatePaperTotals(paper);
        paperRepository.save(paper);
        auditService.logAction(currentUser.getId(), "ADD_SECTION", "QuestionPaper", paperId, null, saved);
        return saved;
    }

    public QuestionPaperQuestion addQuestionToSection(Long paperId, Long sectionId, Long questionId, 
                                                       Double assignedMarks, Integer questionOrder, User currentUser) {
        QuestionPaper paper = getPaperById(paperId);
        QuestionPaperSection section = paper.getSections().stream()
                .filter(s -> s.getId().equals(sectionId))
                .findFirst()
                .orElseThrow(() -> new EntityNotFoundException("Section not found with id: " + sectionId));
        
        Question question = questionRepository.findById(questionId)
                .orElseThrow(() -> new EntityNotFoundException("Question not found with id: " + questionId));
        
        if (questionPaperQuestionRepository.existsByQuestionPaperAndQuestion(paper, question)) {
            throw new IllegalStateException("Question already exists in this paper");
        }
        
        // Fix: Convert Double to BigDecimal for type consistency
        BigDecimal finalAssignedMarks = assignedMarks != null 
                ? BigDecimal.valueOf(assignedMarks) 
                : BigDecimal.valueOf(question.getMarks().doubleValue());
        
        QuestionPaperQuestion qpq = QuestionPaperQuestion.builder()
                .questionPaper(paper)
                .section(section)
                .question(question)
                .questionOrder(questionOrder != null ? questionOrder : section.getQuestions().size() + 1)
                .assignedMarks(finalAssignedMarks)
                .build();
        
        QuestionPaperQuestion saved = questionPaperQuestionRepository.save(qpq);
        section.getQuestions().add(saved);
        recalculatePaperTotals(paper);
        paperRepository.save(paper);
        
        question.setUsageCount(question.getUsageCount() + 1);
        questionRepository.save(question);
        
        auditService.logAction(currentUser.getId(), "ADD_QUESTION", "QuestionPaper", paperId, null, saved);
        return saved;
    }

    public void removeQuestionFromPaper(Long paperId, Long questionPaperQuestionId, User currentUser) {
        QuestionPaperQuestion qpq = questionPaperQuestionRepository.findById(questionPaperQuestionId)
                .orElseThrow(() -> new EntityNotFoundException("Question paper question not found"));
        
        QuestionPaper paper = getPaperById(paperId);
        QuestionPaperSection section = qpq.getSection();
        section.getQuestions().remove(qpq);
        questionPaperQuestionRepository.delete(qpq);
        recalculatePaperTotals(paper);
        paperRepository.save(paper);
        auditService.logAction(currentUser.getId(), "REMOVE_QUESTION", "QuestionPaper", paperId, qpq, null);
    }

    public void reorderQuestions(Long paperId, List<Long> questionIdsInOrder, User currentUser) {
        QuestionPaper paper = getPaperById(paperId);
        for (int i = 0; i < questionIdsInOrder.size(); i++) {
            QuestionPaperQuestion qpq = questionPaperQuestionRepository.findById(questionIdsInOrder.get(i))
                    .orElseThrow(() -> new EntityNotFoundException("Question paper question not found"));
            qpq.setQuestionOrder(i + 1);
            questionPaperQuestionRepository.save(qpq);
        }
        auditService.logAction(currentUser.getId(), "REORDER_QUESTIONS", "QuestionPaper", paperId, null, questionIdsInOrder);
    }

    public QuestionPaper clonePaper(Long paperId, User currentUser) {
        QuestionPaper original = getPaperById(paperId);
        QuestionPaper clone = clonePaper(original);
        clone.setTitle(original.getTitle() + " (Copy)");
        clone.setCode(generatePaperCode(original.getSubject()));
        clone.setStatus(QuestionPaper.PaperStatus.DRAFT);
        clone.setVersion(1);
        clone.setCreatedBy(currentUser);
        clone.setCreatedAt(LocalDateTime.now());
        clone.setApprovedBy(null);
        clone.setApprovedAt(null);
        clone.setTemplateId(original.getId());
        clone.setIsTemplate(false);
        
        QuestionPaper saved = paperRepository.save(clone);
        
        for (QuestionPaperSection section : original.getSections()) {
            QuestionPaperSection newSection = cloneSection(section, saved);
            sectionRepository.save(newSection);
            for (QuestionPaperQuestion qpq : section.getQuestions()) {
                QuestionPaperQuestion newQpq = cloneQuestionPaperQuestion(qpq, saved, newSection);
                questionPaperQuestionRepository.save(newQpq);
                newSection.getQuestions().add(newQpq);
            }
            saved.getSections().add(newSection);
        }
        
        recalculatePaperTotals(saved);
        paperRepository.save(saved);
        auditService.logAction(currentUser.getId(), "CLONE", "QuestionPaper", paperId, original, saved);
        return saved;
    }

    // Made public so it can be called from QuestionPaperGenerationService
    public void recalculatePaperTotals(QuestionPaper paper) {
        BigDecimal totalMarks = BigDecimal.ZERO;
        int totalQuestions = 0;
        for (QuestionPaperSection section : paper.getSections()) {
            BigDecimal sectionMarks = BigDecimal.ZERO;
            for (QuestionPaperQuestion qpq : section.getQuestions()) {
                if (!qpq.getIsBonus()) {
                    sectionMarks = sectionMarks.add(qpq.getAssignedMarks());
                }
                totalQuestions++;
            }
            section.setSectionMarks(sectionMarks);
            totalMarks = totalMarks.add(sectionMarks);
        }
        paper.setTotalMarks(totalMarks);
        if (paper.getPassingMarks() == null || paper.getPassingMarks().compareTo(BigDecimal.ZERO) == 0 
                || paper.getPassingMarks().compareTo(totalMarks) > 0) {
            paper.setPassingMarks(totalMarks.multiply(BigDecimal.valueOf(0.4)));
        }
    }

    private String generatePaperCode(String subject) {
        String prefix = subject.length() >= 3 ? subject.substring(0, 3).toUpperCase() : "QP";
        long count = paperRepository.count() + 1;
        return String.format("%s-%05d", prefix, count);
    }

    private QuestionPaper clonePaper(QuestionPaper original) {
        QuestionPaper clone = new QuestionPaper();
        clone.setTitle(original.getTitle());
        clone.setDescription(original.getDescription());
        clone.setSubject(original.getSubject());
        clone.setType(original.getType());
        clone.setDurationMinutes(original.getDurationMinutes());
        clone.setTotalMarks(original.getTotalMarks());
        clone.setPassingMarks(original.getPassingMarks());
        clone.setNegativeMarkingEnabled(original.getNegativeMarkingEnabled());
        clone.setShuffleQuestions(original.getShuffleQuestions());
        clone.setShuffleOptions(original.getShuffleOptions());
        clone.setShowResultsImmediately(original.getShowResultsImmediately());
        clone.setAllowReview(original.getAllowReview());
        clone.setMaxAttempts(original.getMaxAttempts());
        clone.setExamDate(original.getExamDate());
        clone.setExamEndDate(original.getExamEndDate());
        clone.setInstructions(original.getInstructions());
        clone.setTags(new HashSet<>(original.getTags()));
        return clone;
    }

    private QuestionPaperSection cloneSection(QuestionPaperSection original, QuestionPaper newPaper) {
        QuestionPaperSection clone = new QuestionPaperSection();
        clone.setName(original.getName());
        clone.setDescription(original.getDescription());
        clone.setSectionOrder(original.getSectionOrder());
        clone.setSectionMarks(original.getSectionMarks());
        clone.setTimeLimitMinutes(original.getTimeLimitMinutes());
        clone.setIsMandatory(original.getIsMandatory());
        clone.setShuffleQuestions(original.getShuffleQuestions());
        clone.setMinQuestionsToAttempt(original.getMinQuestionsToAttempt());
        clone.setMaxQuestionsToAttempt(original.getMaxQuestionsToAttempt());
        clone.setQuestionPaper(newPaper);
        return clone;
    }

    private QuestionPaperQuestion cloneQuestionPaperQuestion(QuestionPaperQuestion original, QuestionPaper newPaper, QuestionPaperSection newSection) {
        QuestionPaperQuestion clone = new QuestionPaperQuestion();
        clone.setQuestionPaper(newPaper);
        clone.setSection(newSection);
        clone.setQuestion(original.getQuestion());
        clone.setQuestionOrder(original.getQuestionOrder());
        clone.setAssignedMarks(original.getAssignedMarks());
        clone.setIsBonus(original.getIsBonus());
        clone.setIsCompulsory(original.getIsCompulsory());
        return clone;
    }

    public List<QuestionPaper> getTemplates(String subject) {
        if (subject != null) {
            return paperRepository.findByIsTemplateTrueAndSubject(subject);
        }
        return paperRepository.findByIsTemplateTrue();
    }
    
    public List<QuestionPaper> getActivePapers() {
        return paperRepository.findActivePapers(LocalDateTime.now(), QuestionPaper.PaperStatus.PUBLISHED);
    }
    
    public void deletePaper(Long id, User currentUser) {
        QuestionPaper paper = getPaperById(id);
        paper.setDeletedAt(LocalDateTime.now());
        paper.setDeletedBy(currentUser.getId());
        paper.setStatus(QuestionPaper.PaperStatus.ARCHIVED);
        paperRepository.save(paper);
        auditService.logAction(currentUser.getId(), "DELETE", "QuestionPaper", id, paper, null);
    }
}
