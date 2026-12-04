package com.school.backoffice.repository;

import com.school.backoffice.entity.Enrollment;
import com.school.backoffice.entity.SchoolClass;
import com.school.backoffice.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface EnrollmentRepository extends JpaRepository<Enrollment, Long> {

    Optional<Enrollment> findByStudentAndSchoolClassAndAcademicYear(Student student, SchoolClass schoolClass, String academicYear);
    
    List<Enrollment> findByStudentId(Long studentId);
    
    List<Enrollment> findBySchoolClassId(Long classId);
    
    List<Enrollment> findByStudentIdAndStatus(Long studentId, Enrollment.EnrollmentStatus status);
    
    List<Enrollment> findBySchoolClassIdAndStatus(Long classId, Enrollment.EnrollmentStatus status);
    
    long countBySchoolClassIdAndStatus(Long classId, Enrollment.EnrollmentStatus status);
    
    @Query("SELECT e FROM Enrollment e WHERE e.student.id = :studentId AND e.schoolClass.id = :classId")
    Optional<Enrollment> findByStudentIdAndClassId(@Param("studentId") Long studentId, @Param("classId") Long classId);
}
