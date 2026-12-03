package com.school.backoffice.repository;

import com.school.backoffice.model.Enrollment;
import com.school.backoffice.model.Student;
import com.school.backoffice.model.Class;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EnrollmentRepository extends JpaRepository<Enrollment, Long> {
    Optional<Enrollment> findByStudentAndClass(Student student, Class clazz);
    
    List<Enrollment> findByStudent(Student student);
    
    List<Enrollment> findByClass(Class clazz);
    
    List<Enrollment> findByStatus(Enrollment.EnrollmentStatus status);
    
    @Query("SELECT e FROM Enrollment e WHERE e.student.id = :studentId AND e.clazz.id = :classId")
    Optional<Enrollment> findByStudentIdAndClassId(@Param("studentId") Long studentId, @Param("classId") Long classId);
    
    boolean existsByStudentAndClass(Student student, Class clazz);
    
    long countByClassAndStatus(Class clazz, Enrollment.EnrollmentStatus status);
    
    long countByStatus(Enrollment.EnrollmentStatus status);
}
