package com.school.backoffice.service;

import com.school.backoffice.audit.AuditService;
import com.school.backoffice.model.Question;
import com.school.backoffice.model.User;
import com.school.backoffice.repository.QuestionRepository;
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

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Validated
@Transactional
public class QuestionService {
    private final QuestionRepository questionRepository;
    private final AuditService auditService;

    public Question createQuestion(@Valid Question question, User currentUser) {
        question.setCreatedBy(currentUser);
        question.setVersion(1);
        question.setCreatedAt(LocalDateTime.now());
        Question saved = questionRepository.save(question);
        auditService.logAction(currentUser.getId(), "CREATE", "Question", saved.getId(), null, saved);
        return saved;
    }

    @Cacheable(value = "questions", key = "#id")
    public Question getQuestionById(Long id) {
        return questionRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Question not found with id: " + id));
    }

    public Page<Question> getAllQuestions(Pageable pageable) {
        return questionRepository.findAll(pageable);
    }

    public Page<Question> getQuestionsBySubjectAndStatus(String subject, Question.QuestionStatus status, Pageable pageable) {
        return questionRepository.findBySubjectAndStatusAndIsActiveTrue(subject, status, pageable);
    }

    public Page<Question> searchQuestions(String subject, Question.QuestionStatus status, String topic,
                                          Question.DifficultyLevel difficulty, Question.QuestionType type,
                                          Set<String> tags, Double minMarks, Double maxMarks,
                                          String searchText, Integer gradeLevel, Boolean isImageBased, Pageable pageable) {
        return questionRepository.findQuestionsForPaperGeneration(subject, status, topic, difficulty, type,
                tags != null && !tags.isEmpty() ? tags.iterator().next() : null,
                minMarks, maxMarks, gradeLevel, isImageBased, searchText, pageable);
    }

    @CacheEvict(value = "questions", key = "#id")
    public Question updateQuestion(Long id, @Valid Question questionDetails, User currentUser) {
        Question question = getQuestionById(id);
        Question oldQuestion = cloneQuestion(question);
        
        question.setQuestionText(questionDetails.getQuestionText());
        question.setSubject(questionDetails.getSubject());
        question.setTopic(questionDetails.getTopic());
        question.setSubTopic(questionDetails.getSubTopic());
        question.setType(questionDetails.getType());
        question.setDifficulty(questionDetails.getDifficulty());
        question.setMarks(questionDetails.getMarks());
        question.setNegativeMarks(questionDetails.getNegativeMarks());
        question.setEstimatedTimeSeconds(questionDetails.getEstimatedTimeSeconds());
        question.setOptions(questionDetails.getOptions());
        question.setCorrectAnswers(questionDetails.getCorrectAnswers());
        question.setExplanation(questionDetails.getExplanation());
        question.setHint(questionDetails.getHint());
        question.setTags(questionDetails.getTags());
        question.setGradeLevel(questionDetails.getGradeLevel());
        question.setIsImageBased(questionDetails.getIsImageBased());
        question.setImageInstruction(questionDetails.getImageInstruction());
        question.setAnswerImageUrl(questionDetails.getAnswerImageUrl());
        question.setCanvasWidth(questionDetails.getCanvasWidth());
        question.setCanvasHeight(questionDetails.getCanvasHeight());
        question.setBackgroundImageUrl(questionDetails.getBackgroundImageUrl());
        question.setVersion(question.getVersion() + 1);
        question.setUpdatedAt(LocalDateTime.now());
        
        Question saved = questionRepository.save(question);
        auditService.logAction(currentUser.getId(), "UPDATE", "Question", id, oldQuestion, saved);
        return saved;
    }

    @CacheEvict(value = "questions", key = "#id")
    public Question updateQuestionStatus(Long id, Question.QuestionStatus status, User currentUser) {
        Question question = getQuestionById(id);
        Question.QuestionStatus oldStatus = question.getStatus();
        question.setStatus(status);
        question.setUpdatedAt(LocalDateTime.now());
        
        if (status == Question.QuestionStatus.APPROVED) {
            question.setApprovedBy(currentUser);
            question.setApprovedAt(LocalDateTime.now());
        }
        
        Question saved = questionRepository.save(question);
        auditService.logAction(currentUser.getId(), "STATUS_CHANGE", "Question", id, 
                "Status: " + oldStatus, "Status: " + status);
        return saved;
    }

    @CacheEvict(value = "questions", key = "#id")
    public void deleteQuestion(Long id, User currentUser) {
        Question question = getQuestionById(id);
        question.setDeletedAt(LocalDateTime.now());
        question.setDeletedBy(currentUser.getId());
        question.setIsActive(false);
        questionRepository.save(question);
        auditService.logAction(currentUser.getId(), "SOFT_DELETE", "Question", id, question, null);
    }

    public void hardDeleteQuestion(Long id, User currentUser) {
        Question question = getQuestionById(id);
        questionRepository.delete(question);
        auditService.logAction(currentUser.getId(), "HARD_DELETE", "Question", id, question, null);
    }

    public List<Question> getQuestionsForPaperGeneration(String subject, Question.QuestionStatus status,
                                                          String topic, Question.DifficultyLevel difficulty,
                                                          Question.QuestionType type, int limit) {
        return questionRepository.findQuestionsForPaperGeneration(subject, status, topic, difficulty, type,
                null, null, null, null, null, null, Pageable.ofSize(limit)).getContent();
    }

    public void incrementUsageCount(Long questionId) {
        questionRepository.findById(questionId).ifPresent(q -> {
            q.setUsageCount(q.getUsageCount() + 1);
            questionRepository.save(q);
        });
    }

    private Question cloneQuestion(Question question) {
        Question clone = new Question();
        clone.setId(question.getId());
        clone.setQuestionText(question.getQuestionText());
        clone.setSubject(question.getSubject());
        clone.setTopic(question.getTopic());
        clone.setSubTopic(question.getSubTopic());
        clone.setType(question.getType());
        clone.setDifficulty(question.getDifficulty());
        clone.setStatus(question.getStatus());
        clone.setMarks(question.getMarks());
        clone.setNegativeMarks(question.getNegativeMarks());
        clone.setEstimatedTimeSeconds(question.getEstimatedTimeSeconds());
        clone.setOptions(new HashSet<>(question.getOptions()));
        clone.setCorrectAnswers(new HashSet<>(question.getCorrectAnswers()));
        clone.setExplanation(question.getExplanation());
        clone.setHint(question.getHint());
        clone.setTags(new HashSet<>(question.getTags()));
        clone.setGradeLevel(question.getGradeLevel());
        clone.setIsImageBased(question.getIsImageBased());
        clone.setImageInstruction(question.getImageInstruction());
        clone.setAnswerImageUrl(question.getAnswerImageUrl());
        clone.setCanvasWidth(question.getCanvasWidth());
        clone.setCanvasHeight(question.getCanvasHeight());
        clone.setBackgroundImageUrl(question.getBackgroundImageUrl());
        clone.setVersion(question.getVersion());
        clone.setIsActive(question.getIsActive());
        clone.setUsageCount(question.getUsageCount());
        clone.setSuccessRate(question.getSuccessRate());
        return clone;
    }
}
