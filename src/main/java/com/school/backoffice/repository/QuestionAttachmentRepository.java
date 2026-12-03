package com.school.backoffice.repository;

import com.school.backoffice.model.Question;
import com.school.backoffice.model.QuestionAttachment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
public interface QuestionAttachmentRepository extends JpaRepository<QuestionAttachment, Long> {
    List<QuestionAttachment> findByQuestionIdOrderByDisplayOrderAsc(Long questionId);
    
    List<QuestionAttachment> findByQuestionIdAndType(Long questionId, QuestionAttachment.AttachmentType type);
    
    boolean existsByQuestionIdAndType(Long questionId, QuestionAttachment.AttachmentType type);
    
    @Modifying
    @Transactional
    @Query("UPDATE QuestionAttachment a SET a.isMainImage = false WHERE a.question.id = :questionId")
    void unsetMainImageForQuestion(@Param("questionId") Long questionId);
    
    @Query("SELECT a FROM QuestionAttachment a WHERE a.question.id = :questionId AND a.isMainImage = true")
    QuestionAttachment findMainImageByQuestionId(@Param("questionId") Long questionId);
}
