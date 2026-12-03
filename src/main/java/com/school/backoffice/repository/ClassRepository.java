package com.school.backoffice.repository;

import com.school.backoffice.model.Class;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ClassRepository extends JpaRepository<Class, Long> {
    Optional<Class> findByClassName(String className);
    
    List<Class> findByStatus(Class.ClassStatus status);
    
    List<Class> findByGradeLevel(Integer gradeLevel);
    
    List<Class> findByAcademicYear(String academicYear);
    
    @Query("SELECT c FROM Class c WHERE LOWER(c.className) LIKE LOWER(CONCAT('%', :name, '%'))")
    List<Class> searchByName(@Param("name") String name);
    
    @Query("SELECT c FROM Class c JOIN c.students s WHERE s.id = :studentId")
    List<Class> findByStudentId(@Param("studentId") Long studentId);
    
    @Query("SELECT c FROM Class c JOIN c.teachers t WHERE t.id = :teacherId")
    List<Class> findByTeacherId(@Param("teacherId") Long teacherId);
    
    long countByStatus(Class.ClassStatus status);
}
