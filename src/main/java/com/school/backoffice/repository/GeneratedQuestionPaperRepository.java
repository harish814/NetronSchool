package com.school.backoffice.repository;

import com.school.backoffice.model.GeneratedQuestionPaper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface GeneratedQuestionPaperRepository extends JpaRepository<GeneratedQuestionPaper, Long> {
    Page<GeneratedQuestionPaper> findByGenerationRuleOrderByCreatedAtDesc(QuestionPaperGenerationRule rule, Pageable pageable);
    
    Page<GeneratedQuestionPaper> findByGeneratedByOrderByCreatedAtDesc(User user, Pageable pageable);
    
    List<GeneratedQuestionPaper> findByStatus(GeneratedQuestionPaper.GenerationStatus status);
}
