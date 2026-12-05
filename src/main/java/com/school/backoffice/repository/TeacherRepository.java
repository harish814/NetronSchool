package com.school.backoffice.repository;

import com.school.backoffice.entity.QuestionPaper;
import com.school.backoffice.entity.Teacher;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TeacherRepository extends JpaRepository<Teacher, Long> {

    Optional<Teacher> findByEmail(String email);
    
    Optional<Teacher> findByEmployeeId(String employeeId);
    
    boolean existsByEmail(String email);
    
    boolean existsByEmployeeId(String employeeId);
    
    List<Teacher> findByStatus(Teacher.TeacherStatus status);
    
    @Query("SELECT t FROM Teacher t WHERE LOWER(t.firstName) LIKE LOWER(CONCAT('%', :name, '%')) " +
           "OR LOWER(t.lastName) LIKE LOWER(CONCAT('%', :name, '%')) " +
           "OR LOWER(t.email) LIKE LOWER(CONCAT('%', :name, '%'))")
    List<Teacher> searchByNameOrEmail(@Param("name") String name);
    
    List<Teacher> findBySubjectsContaining(String subject);
    
    // Question Paper related queries
    @Query("SELECT qp FROM QuestionPaper qp WHERE qp.teacher.id = :teacherId")
    List<QuestionPaper> findByTeacherId(@Param("teacherId") Long teacherId);
    
    @Query("SELECT qp FROM QuestionPaper qp WHERE qp.teacher.id = :teacherId AND qp.status = :status")
    List<QuestionPaper> findByTeacherIdAndStatus(@Param("teacherId") Long teacherId, @Param("status") QuestionPaper.QuestionPaperStatus status);

    @Query("SELECT count(qp) FROM QuestionPaper qp WHERE qp.teacher.id = :teacherId")
    long countByTeacherId(@Param("teacherId") Long teacherId);
}
