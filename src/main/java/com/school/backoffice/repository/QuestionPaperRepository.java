package com.school.backoffice.repository;

import com.school.backoffice.entity.QuestionPaper;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface QuestionPaperRepository extends JpaRepository<QuestionPaper, Long> {

    List<QuestionPaper> findByTeacherId(Long teacherId);
    
    List<QuestionPaper> findBySchoolClassId(Long classId);
    
    List<QuestionPaper> findByTeacherIdAndStatus(Long teacherId, QuestionPaper.QuestionPaperStatus status);
    
    List<QuestionPaper> findBySchoolClassIdAndStatus(Long classId, QuestionPaper.QuestionPaperStatus status);
    
    @Query("SELECT qp FROM QuestionPaper qp WHERE qp.teacher.id = :teacherId AND qp.schoolClass.id = :classId")
    List<QuestionPaper> findByTeacherIdAndSchoolClassId(@Param("teacherId") Long teacherId, @Param("classId") Long classId);
    
    @Query("SELECT qp FROM QuestionPaper qp WHERE qp.subject = :subject AND qp.academicYear = :academicYear")
    List<QuestionPaper> findBySubjectAndAcademicYear(@Param("subject") String subject, @Param("academicYear") String academicYear);
    
    Page<QuestionPaper> findByTeacherId(Long teacherId, Pageable pageable);
    
    Page<QuestionPaper> findBySchoolClassId(Long classId, Pageable pageable);
    
    @Query("SELECT qp FROM QuestionPaper qp WHERE LOWER(qp.title) LIKE LOWER(CONCAT('%', :search, '%')) " +
           "OR LOWER(qp.subject) LIKE LOWER(CONCAT('%', :search, '%'))")
    Page<QuestionPaper> searchByTitleOrSubject(@Param("search") String search, Pageable pageable);
    
    long countByTeacherIdAndStatus(Long teacherId, QuestionPaper.QuestionPaperStatus status);
    
    long countBySchoolClassIdAndStatus(Long classId, QuestionPaper.QuestionPaperStatus status);
    
    @Query("SELECT qp FROM QuestionPaper qp LEFT JOIN FETCH qp.questions q LEFT JOIN FETCH q.images " +
           "WHERE qp.id = :id")
    Optional<QuestionPaper> findByIdWithQuestionsAndImages(@Param("id") Long id);
}
