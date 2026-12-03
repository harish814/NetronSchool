package com.school.backoffice.service;

import com.school.backoffice.model.*;
import com.school.backoffice.repository.*;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class QuestionPaperGenerationService {
    private final QuestionPaperGenerationRuleRepository ruleRepository;
    private final GeneratedQuestionPaperRepository generatedPaperRepository;
    private final QuestionPaperRepository paperRepository;
    private final QuestionPaperSectionRepository sectionRepository;
    private final QuestionPaperQuestionRepository questionPaperQuestionRepository;
    private final QuestionRepository questionRepository;
    private final QuestionPaperService paperService;
    private final AuditService auditService;

    @Transactional
    public GeneratedQuestionPaper generatePaper(Long ruleId, User currentUser, Map<String, Object> parameters) {
        QuestionPaperGenerationRule rule = ruleRepository.findById(ruleId)
                .orElseThrow(() -> new EntityNotFoundException("Generation rule not found with id: " + ruleId));

        GeneratedQuestionPaper generated = GeneratedQuestionPaper.builder()
                .title(rule.getName() + " - " + LocalDateTime.now().format(java.time.format.DateTimeFormatter.ISO_LOCAL_DATE_TIME))
                .generationRule(rule)
                .status(GeneratedQuestionPaper.GenerationStatus.IN_PROGRESS)
                .generatedBy(currentUser)
                .generationParameters(parameters.toString())
                .createdAt(LocalDateTime.now())
                .build();

        generated = generatedPaperRepository.save(generated);

        try {
            long startTime = System.currentTimeMillis();
            
            QuestionPaper paper = buildPaperFromRule(rule, parameters);
            paper.setTitle(generated.getTitle());
            paper.setCreatedBy(currentUser);
            paper.setStatus(QuestionPaper.PaperStatus.DRAFT);
            paper = paperRepository.save(paper);
            
            // Add sections and questions based on rule
            populatePaperFromRule(paper, rule, parameters);
            
            paper = paperRepository.save(paper);
            paperService.recalculatePaperTotals(paper);
            paper = paperRepository.save(paper);
            
            generated.setQuestionPaper(paper);
            generated.setStatus(GeneratedQuestionPaper.GenerationStatus.COMPLETED);
            generated.setTotalQuestions(paper.getSections().stream().mapToInt(s -> s.getQuestions().size()).sum());
            generated.setTotalMarks(paper.getTotalMarks());
            generated.setGenerationTimeMs(System.currentTimeMillis() - startTime);
            generated.setCompletedAt(LocalDateTime.now());
            
            generatedPaperRepository.save(generated);
            auditService.logAction(currentUser.getId(), "GENERATE", "QuestionPaper", paper.getId(), rule, paper);
            
            return generated;
        } catch (Exception e) {
            log.error("Failed to generate question paper", e);
            generated.setStatus(GeneratedQuestionPaper.GenerationStatus.FAILED);
            generated.setErrorMessage(e.getMessage());
            generated.setCompletedAt(LocalDateTime.now());
            generatedPaperRepository.save(generated);
            throw new RuntimeException("Failed to generate question paper: " + e.getMessage(), e);
        }
    }

    @Transactional
    public GeneratedQuestionPaper generatePaperFromTemplate(Long templateId, Long ruleId, User currentUser) {
        QuestionPaper template = paperRepository.findById(templateId)
                .orElseThrow(() -> new EntityNotFoundException("Template paper not found with id: " + templateId));
        
        QuestionPaperGenerationRule rule = ruleRepository.findById(ruleId)
                .orElseThrow(() -> new EntityNotFoundException("Generation rule not found with id: " + ruleId));

        GeneratedQuestionPaper generated = GeneratedQuestionPaper.builder()
                .title(template.getTitle() + " - Generated " + LocalDateTime.now().format(java.time.format.DateTimeFormatter.ISO_LOCAL_DATE_TIME))
                .generationRule(rule)
                .templatePaper(template)
                .status(GeneratedQuestionPaper.GenerationStatus.IN_PROGRESS)
                .generatedBy(currentUser)
                .createdAt(LocalDateTime.now())
                .build();

        generated = generatedPaperRepository.save(generated);

        try {
            long startTime = System.currentTimeMillis();
            
            // Clone template and replace questions based on rule
            QuestionPaper paper = paperService.clonePaper(templateId, currentUser);
            paper.setTitle(generated.getTitle());
            paper.setStatus(QuestionPaper.PaperStatus.DRAFT);
            
            // Replace questions in each section based on rule
            replaceQuestionsInPaper(paper, rule);
            
            paper = paperRepository.save(paper);
            paperService.recalculatePaperTotals(paper);
            paper = paperRepository.save(paper);
            
            generated.setQuestionPaper(paper);
            generated.setStatus(GeneratedQuestionPaper.GenerationStatus.COMPLETED);
            generated.setTotalQuestions(paper.getSections().stream().mapToInt(s -> s.getQuestions().size()).sum());
            generated.setTotalMarks(paper.getTotalMarks());
            generated.setGenerationTimeMs(System.currentTimeMillis() - startTime);
            generated.setCompletedAt(LocalDateTime.now());
            
            generatedPaperRepository.save(generated);
            return generated;
        } catch (Exception e) {
            log.error("Failed to generate question paper from template", e);
            generated.setStatus(GeneratedQuestionPaper.GenerationStatus.FAILED);
            generated.setErrorMessage(e.getMessage());
            generated.setCompletedAt(LocalDateTime.now());
            generatedPaperRepository.save(generated);
            throw new RuntimeException("Failed to generate question paper: " + e.getMessage(), e);
        }
    }

    private QuestionPaper buildPaperFromRule(QuestionPaperGenerationRule rule, Map<String, Object> parameters) {
        return QuestionPaper.builder()
                .subject(rule.getSubject())
                .type(QuestionPaper.PaperType.EXAM)
                .durationMinutes(rule.getDurationMinutes() != null ? rule.getDurationMinutes() : 60)
                .negativeMarkingEnabled(false)
                .shuffleQuestions(true)
                .shuffleOptions(true)
                .allowReview(true)
                .maxAttempts(1)
                .instructions("Generated from rule: " + rule.getName())
                .tags(new HashSet<>(Collections.singletonList("auto-generated")))
                .build();
    }

    private void populatePaperFromRule(QuestionPaper paper, QuestionPaperGenerationRule rule, Map<String, Object> parameters) {
        int totalQuestions = rule.getTotalQuestions() != null ? rule.getTotalQuestions() : 50;
        double totalMarks = rule.getTotalMarks() != null ? rule.getTotalMarks() : totalQuestions * 1.0;
        
        // Create sections based on topic distribution
        Map<String, Integer> topicDist = rule.getTopicDistribution();
        if (topicDist.isEmpty()) {
            // Single section
            createSectionAndAddQuestions(paper, "General", totalQuestions, totalMarks, rule, parameters);
        } else {
            // Multiple sections per topic
            for (Map.Entry<String, Integer> entry : topicDist.entrySet()) {
                String topic = entry.getKey();
                int percentage = entry.getValue();
                int topicQuestions = (int) Math.round(totalQuestions * percentage / 100.0);
                double topicMarks = totalMarks * percentage / 100.0;
                createSectionAndAddQuestions(paper, topic, topicQuestions, topicMarks, rule, parameters);
            }
        }
    }

    private void createSectionAndAddQuestions(QuestionPaper paper, String sectionName, int questionCount, 
                                               double sectionMarks, QuestionPaperGenerationRule rule,
                                               Map<String, Object> parameters) {
        QuestionPaperSection section = QuestionPaperSection.builder()
                .name(sectionName)
                .sectionOrder(paper.getSections().size() + 1)
                .sectionMarks(sectionMarks)
                .isMandatory(true)
                .shuffleQuestions(true)
                .questionPaper(paper)
                .build();
        
        section = sectionRepository.save(section);
        paper.getSections().add(section);
        
        // Select questions based on rule criteria
        List<Question> selectedQuestions = selectQuestionsForSection(sectionName, questionCount, rule, parameters);
        
        double marksPerQuestion = questionCount > 0 ? sectionMarks / questionCount : 0;
        for (int i = 0; i < selectedQuestions.size(); i++) {
            Question question = selectedQuestions.get(i);
            QuestionPaperQuestion qpq = QuestionPaperQuestion.builder()
                    .questionPaper(paper)
                    .section(section)
                    .question(question)
                    .questionOrder(i + 1)
                    .assignedMarks(marksPerQuestion)
                    .build();
            questionPaperQuestionRepository.save(qpq);
            section.getQuestions().add(qpq);
            
            question.setUsageCount(question.getUsageCount() + 1);
            questionRepository.save(question);
        }
    }

    private List<Question> selectQuestionsForSection(String topic, int count, QuestionPaperGenerationRule rule,
                                                      Map<String, Object> parameters) {
        List<Question> allQuestions = new ArrayList<>();
        
        // Get questions matching criteria
        Pageable pageable = Pageable.ofSize(count * 3); // Get 3x to allow filtering
        
        // Check if this is for kindergarten
        Integer gradeLevel = (Integer) parameters.get("gradeLevel");
        Boolean isImageBased = (Boolean) parameters.get("isImageBased");
        
        List<Question> candidates = questionRepository.findQuestionsForPaperGeneration(
                rule.getSubject(),
                Question.QuestionStatus.APPROVED,
                topic,
                null, // difficulty - will filter below
                null, // type - will filter below
                null, // tags
                null, // minMarks
                null, // maxMarks
                gradeLevel, // gradeLevel
                isImageBased, // isImageBased
                null, // searchText
                pageable
        ).getContent();
        
        // Filter by difficulty distribution
        Map<Question.DifficultyLevel, Integer> diffDist = rule.getDifficultyDistribution();
        if (!diffDist.isEmpty()) {
            candidates = filterByDifficultyDistribution(candidates, diffDist, count);
        }
        
        // Filter by type distribution
        Map<Question.QuestionType, Integer> typeDist = rule.getTypeDistribution();
        if (!typeDist.isEmpty()) {
            candidates = filterByTypeDistribution(candidates, typeDist, count);
        }
        
        // Prefer unused questions if configured
        if (rule.getPreferUnusedQuestions()) {
            candidates.sort(Comparator.comparingInt(Question::getUsageCount));
        }
        
        // Apply tag filters
        if (!rule.getRequiredTags().isEmpty()) {
            candidates = candidates.stream()
                    .filter(q -> q.getTags().containsAll(rule.getRequiredTags()))
                    .collect(Collectors.toList());
        }
        
        if (!rule.getExcludedTags().isEmpty()) {
            candidates = candidates.stream()
                    .filter(q -> Collections.disjoint(q.getTags(), rule.getExcludedTags()))
                    .collect(Collectors.toList());
        }
        
        // Apply success rate filters
        if (rule.getMinSuccessRate() != null) {
            candidates = candidates.stream()
                    .filter(q -> q.getSuccessRate() == null || q.getSuccessRate() >= rule.getMinSuccessRate())
                    .collect(Collectors.toList());
        }
        
        if (rule.getMaxSuccessRate() != null) {
            candidates = candidates.stream()
                    .filter(q -> q.getSuccessRate() == null || q.getSuccessRate() <= rule.getMaxSuccessRate())
                    .collect(Collectors.toList());
        }
        
        return candidates.stream().limit(count).collect(Collectors.toList());
    }

    private List<Question> filterByDifficultyDistribution(List<Question> candidates, 
                                                           Map<Question.DifficultyLevel, Integer> distribution,
                                                           int totalCount) {
        List<Question> result = new ArrayList<>();
        for (Map.Entry<Question.DifficultyLevel, Integer> entry : distribution.entrySet()) {
            Question.DifficultyLevel difficulty = entry.getKey();
            int percentage = entry.getValue();
            int needed = (int) Math.round(totalCount * percentage / 100.0);
            
            List<Question> diffQuestions = candidates.stream()
                    .filter(q -> q.getDifficulty() == difficulty)
                    .limit(needed)
                    .collect(Collectors.toList());
            result.addAll(diffQuestions);
        }
        return result;
    }

    private List<Question> filterByTypeDistribution(List<Question> candidates,
                                                     Map<Question.QuestionType, Integer> distribution,
                                                     int totalCount) {
        List<Question> result = new ArrayList<>();
        for (Map.Entry<Question.QuestionType, Integer> entry : distribution.entrySet()) {
            Question.QuestionType type = entry.getKey();
            int percentage = entry.getValue();
            int needed = (int) Math.round(totalCount * percentage / 100.0);
            
            List<Question> typeQuestions = candidates.stream()
                    .filter(q -> q.getType() == type)
                    .limit(needed)
                    .collect(Collectors.toList());
            result.addAll(typeQuestions);
        }
        return result;
    }

    private void replaceQuestionsInPaper(QuestionPaper paper, QuestionPaperGenerationRule rule) {
        for (QuestionPaperSection section : paper.getSections()) {
            List<QuestionPaperQuestion> oldQuestions = new ArrayList<>(section.getQuestions());
            int questionCount = oldQuestions.size();
            double sectionMarks = section.getSectionMarks();
            
            // Remove old questions
            for (QuestionPaperQuestion qpq : oldQuestions) {
                questionPaperQuestionRepository.delete(qpq);
            }
            section.getQuestions().clear();
            
            // Select new questions
            List<Question> newQuestions = selectQuestionsForSection(section.getName(), questionCount, rule, Map.of());
            
            double marksPerQuestion = questionCount > 0 ? sectionMarks / questionCount : 0;
            for (int i = 0; i < newQuestions.size(); i++) {
                Question question = newQuestions.get(i);
                QuestionPaperQuestion qpq = QuestionPaperQuestion.builder()
                        .questionPaper(paper)
                        .section(section)
                        .question(question)
                        .questionOrder(i + 1)
                        .assignedMarks(marksPerQuestion)
                        .build();
                questionPaperQuestionRepository.save(qpq);
                section.getQuestions().add(qpq);
                
                question.setUsageCount(question.getUsageCount() + 1);
                questionRepository.save(question);
            }
        }
    }
}
