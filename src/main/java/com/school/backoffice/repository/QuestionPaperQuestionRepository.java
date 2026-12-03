package com.school.backoffice.repository;

import com.school.backoffice.model.QuestionPaper;
import com.school.backoffice.model.QuestionPaperQuestion;
import com.school.backoffice.model.Question;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface QuestionPaperQuestionRepository extends JpaRepository<QuestionPaperQuestion, Long> {
    List<QuestionPaperQuestion> findByQuestionPaperOrderByQuestionOrderAsc(QuestionPaper questionPaper);
    
    List<QuestionPaperQuestion> findBySectionOrderByQuestionOrderAsc(QuestionPaperSection section);
    
    boolean existsByQuestionPaperAndQuestion(QuestionPaper questionPaper, Question question);
    
    Optional<QuestionPaperQuestion> findByQuestionPaperAndQuestion(QuestionPaper questionPaper, Question question);
}
