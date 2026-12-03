package com.school.backoffice.repository;

import com.school.backoffice.model.QuestionPaperSection;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface QuestionPaperSectionRepository extends JpaRepository<QuestionPaperSection, Long> {
    List<QuestionPaperSection> findByQuestionPaperOrderBySectionOrderAsc(QuestionPaper questionPaper);
}
