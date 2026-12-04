package com.school.backoffice.repository;

import com.school.backoffice.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface StudentRepository extends JpaRepository<Student, Long> {

    Optional<Student> findByEmail(String email);
    
    Optional<Student> findByStudentId(String studentId);
    
    boolean existsByEmail(String email);
    
    boolean existsByStudentId(String studentId);
    
    List<Student> findByStatus(Student.StudentStatus status);
    
    @Query("SELECT s FROM Student s WHERE LOWER(s.firstName) LIKE LOWER(CONCAT('%', :name, '%')) " +
           "OR LOWER(s.lastName) LIKE LOWER(CONCAT('%', :name, '%')) " +
           "OR LOWER(s.email) LIKE LOWER(CONCAT('%', :name, '%'))")
    List<Student> searchByNameOrEmail(@Param("name") String name);
    
    long countByStatus(Student.StudentStatus status);
}
