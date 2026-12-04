package com.school.backoffice.repository;

import com.school.backoffice.entity.Question;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface QuestionRepository extends JpaRepository<Question, Long> {

    List<Question> findByQuestionPaperId(Long questionPaperId);
    
    List<Question> findByQuestionPaperIdOrderByOrderIndexAsc(Long questionPaperId);
    
    @Query("SELECT q FROM Question q WHERE q.questionPaper.id = :paperId AND q.questionType = :type")
    List<Question> findByQuestionPaperIdAndType(@Param("paperId") Long paperId, @Param("type") Question.QuestionType type);
    
    Page<Question> findByQuestionPaperId(Long questionPaperId, Pageable pageable);
    
    @Query("SELECT q FROM Question q LEFT JOIN FETCH q.images WHERE q.id = :id")
    Optional<Question> findByIdWithImages(@Param("id") Long id);
    
    long countByQuestionPaperId(Long questionPaperId);
    
    @Query("SELECT MAX(q.orderIndex) FROM Question q WHERE q.questionPaper.id = :paperId")
    Integer findMaxOrderIndexByQuestionPaperId(@Param("paperId") Long paperId);
    
    @Query("DELETE FROM Question q WHERE q.questionPaper.id = :paperId")
    void deleteByQuestionPaperId(@Param("paperId") Long paperId);
}
