package com.school.backoffice.repository;

import com.school.backoffice.model.Grade;
import com.school.backoffice.model.Class;
import com.school.backoffice.model.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface GradeRepository extends JpaRepository<Grade, Long> {
    List<Grade> findByStudent(Student student);
    
    List<Grade> findByClass(Class clazz);
    
    List<Grade> findByStudentAndClass(Student student, Class clazz);
    
    List<Grade> findByType(Grade.GradeType type);
    
    List<Grade> findByClassAndType(Class clazz, Grade.GradeType type);
    
    @Query("SELECT AVG(g.score / g.maxScore * 100) FROM Grade g WHERE g.student = :student AND g.clazz = :clazz")
    Double getAveragePercentageByStudentAndClass(@Param("student") Student student, @Param("clazz") Class clazz);
    
    @Query("SELECT AVG(g.score / g.maxScore * 100) FROM Grade g WHERE g.clazz = :clazz AND g.type = :type")
    Double getClassAverageByType(@Param("clazz") Class clazz, @Param("type") Grade.GradeType type);
    
    @Query("SELECT g FROM Grade g WHERE g.student.id = :studentId AND g.clazz.id = :classId ORDER BY g.gradedDate DESC")
    List<Grade> findByStudentIdAndClassIdOrderByGradedDateDesc(@Param("studentId") Long studentId, @Param("classId") Long classId);
}
