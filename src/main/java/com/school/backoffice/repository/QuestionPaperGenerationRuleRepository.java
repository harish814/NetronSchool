package com.school.backoffice.repository;

import com.school.backoffice.model.QuestionPaperGenerationRule;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface QuestionPaperGenerationRuleRepository extends JpaRepository<QuestionPaperGenerationRule, Long> {
    List<QuestionPaperGenerationRule> findBySubjectAndIsActiveTrue(String subject);
    
    Optional<QuestionPaperGenerationRule> findByName(String name);
    
    Page<QuestionPaperGenerationRule> findBySubjectAndIsActiveTrue(String subject, Pageable pageable);
    
    List<QuestionPaperGenerationRule> findByCreatedByOrderByCreatedAtDesc(User user);
}
