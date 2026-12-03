package com.school.backoffice.repository;

import com.school.backoffice.model.Question;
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
    Page<Question> findBySubjectAndStatusAndIsActiveTrue(String subject, Question.QuestionStatus status, Pageable pageable);
    
    Page<Question> findBySubjectAndTopicAndStatusAndIsActiveTrue(String subject, String topic, Question.QuestionStatus status, Pageable pageable);
    
    Page<Question> findBySubjectAndDifficultyAndStatusAndIsActiveTrue(String subject, Question.DifficultyLevel difficulty, Question.QuestionStatus status, Pageable pageable);
    
    Page<Question> findBySubjectAndTypeAndStatusAndIsActiveTrue(String subject, Question.QuestionType type, Question.QuestionStatus status, Pageable pageable);
    
    @Query("SELECT q FROM Question q WHERE q.subject = :subject AND q.status = :status AND q.isActive = true " +
           "AND (:topic IS NULL OR q.topic = :topic) " +
           "AND (:difficulty IS NULL OR q.difficulty = :difficulty) " +
           "AND (:type IS NULL OR q.type = :type) " +
           "AND (:tags IS NULL OR :tags MEMBER OF q.tags) " +
           "AND (:minMarks IS NULL OR q.marks >= :minMarks) " +
           "AND (:maxMarks IS NULL OR q.marks <= :maxMarks) " +
           "AND (:gradeLevel IS NULL OR q.gradeLevel = :gradeLevel) " +
           "AND (:isImageBased IS NULL OR q.isImageBased = :isImageBased) " +
           "AND (:searchText IS NULL OR LOWER(q.questionText) LIKE LOWER(CONCAT('%', :searchText, '%'))) " +
           "ORDER BY q.usageCount ASC, q.createdAt DESC")
    Page<Question> findQuestionsForPaperGeneration(
            @Param("subject") String subject,
            @Param("status") Question.QuestionStatus status,
            @Param("topic") String topic,
            @Param("difficulty") Question.DifficultyLevel difficulty,
            @Param("type") Question.QuestionType type,
            @Param("tags") String tags,
            @Param("minMarks") Double minMarks,
            @Param("maxMarks") Double maxMarks,
            @Param("gradeLevel") Integer gradeLevel,
            @Param("isImageBased") Boolean isImageBased,
            @Param("searchText") String searchText,
            Pageable pageable);

    @Query("SELECT COUNT(q) FROM Question q WHERE q.subject = :subject AND q.status = :status AND q.isActive = true")
    long countBySubjectAndStatus(String subject, Question.QuestionStatus status);

    @Query("SELECT q FROM Question q WHERE q.subject = :subject AND q.status = :status AND q.isActive = true " +
           "AND q.id NOT IN (SELECT qpq.question.id FROM QuestionPaperQuestion qpq WHERE qpq.questionPaper.id = :paperId) " +
           "ORDER BY q.usageCount ASC, q.createdAt DESC")
    List<Question> findAvailableQuestionsForPaper(@Param("subject") String subject, 
                                                   @Param("status") Question.QuestionStatus status,
                                                   @Param("paperId") Long paperId);

    List<Question> findByCreatedByOrderByCreatedAtDesc(User user);
    
    List<Question> findByApprovedByOrderByApprovedAtDesc(User user);
    
    @Query("SELECT q FROM Question q WHERE q.subject = :subject AND q.status = :status AND q.isActive = true " +
           "ORDER BY q.usageCount ASC")
    List<Question> findLeastUsedQuestions(@Param("subject") String subject, @Param("status") Question.QuestionStatus status);
    
    // Kindergarten-specific queries
    List<Question> findByGradeLevelLessThanEqualAndStatusAndIsActiveTrue(int gradeLevel, Question.QuestionStatus status);
    
    List<Question> findByIsImageBasedTrueAndSubject(String subject);
}
