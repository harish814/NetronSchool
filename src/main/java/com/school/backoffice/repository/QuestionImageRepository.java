package com.school.backoffice.repository;

import com.school.backoffice.entity.QuestionImage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface QuestionImageRepository extends JpaRepository<QuestionImage, Long> {

    List<QuestionImage> findByQuestionId(Long questionId);
    
    List<QuestionImage> findByQuestionIdOrderByOrderIndexAsc(Long questionId);
    
    @Query("SELECT i FROM QuestionImage i WHERE i.question.id = :questionId AND i.imageType = :type")
    List<QuestionImage> findByQuestionIdAndType(@Param("questionId") Long questionId, @Param("type") QuestionImage.ImageType type);
    
    Optional<QuestionImage> findByQuestionIdAndImageType(@Param("questionId") Long questionId, @Param("type") QuestionImage.ImageType type);
    
    long countByQuestionId(Long questionId);
    
    @Query("DELETE FROM QuestionImage i WHERE i.question.id = :questionId")
    void deleteByQuestionId(@Param("questionId") Long questionId);
}
