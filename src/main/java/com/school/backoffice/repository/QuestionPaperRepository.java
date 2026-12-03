package com.school.backoffice.repository;

import com.school.backoffice.model.QuestionPaper;
import com.school.backoffice.model.User;
import com.school.backoffice.model.FeeStructure;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface QuestionPaperRepository extends JpaRepository<QuestionPaper, Long> {
    Page<QuestionPaper> findBySubjectAndStatus(String subject, QuestionPaper.PaperStatus status, Pageable pageable);
    
    Page<QuestionPaper> findByCreatedByOrderByCreatedAtDesc(User user, Pageable pageable);
    
    Page<QuestionPaper> findByStatusAndExamDateBetween(QuestionPaper.PaperStatus status, LocalDateTime start, LocalDateTime end, Pageable pageable);
    
    List<QuestionPaper> findByIsTemplateTrueAndSubject(String subject);
    
    Optional<QuestionPaper> findByCode(String code);
    
    @Query("SELECT qp FROM QuestionPaper qp WHERE qp.subject = :subject AND qp.status IN :statuses " +
           "AND (:type IS NULL OR qp.type = :type) " +
           "AND (:searchText IS NULL OR LOWER(qp.title) LIKE LOWER(CONCAT('%', :searchText, '%')) OR LOWER(qp.description) LIKE LOWER(CONCAT('%', :searchText, '%'))) " +
           "ORDER BY qp.createdAt DESC")
    Page<QuestionPaper> searchPapers(@Param("subject") String subject,
                                      @Param("statuses") List<QuestionPaper.PaperStatus> statuses,
                                      @Param("type") QuestionPaper.PaperType type,
                                      @Param("searchText") String searchText,
                                      Pageable pageable);

    @Query("SELECT qp FROM QuestionPaper qp WHERE qp.examDate <= :now AND qp.examEndDate >= :now AND qp.status = :status")
    List<QuestionPaper> findActivePapers(@Param("now") LocalDateTime now, @Param("status") QuestionPaper.PaperStatus status);

    List<QuestionPaper> findByIsTemplateTrue();
    
    List<QuestionPaper> findByIsTemplateTrueAndSubject(String subject);
    
    List<QuestionPaper> findByStatusAndExamEndDateBefore(QuestionPaper.PaperStatus status, LocalDateTime date);
    
    List<QuestionPaper> findByStatusAndUpdatedAtBefore(QuestionPaper.PaperStatus status, LocalDateTime date);
}
