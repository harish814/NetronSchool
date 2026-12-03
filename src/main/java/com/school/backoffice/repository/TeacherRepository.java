package com.school.backoffice.repository;

import com.school.backoffice.model.Teacher;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TeacherRepository extends JpaRepository<Teacher, Long> {
    Optional<Teacher> findByEmail(String email);
    
    List<Teacher> findByStatus(Teacher.TeacherStatus status);
    
    @Query("SELECT t FROM Teacher t WHERE LOWER(t.firstName) LIKE LOWER(CONCAT('%', :name, '%')) " +
           "OR LOWER(t.lastName) LIKE LOWER(CONCAT('%', :name, '%'))")
    List<Teacher> searchByName(@Param("name") String name);
    
    boolean existsByEmail(String email);
    
    @Query("SELECT t FROM Teacher t JOIN t.subjects s WHERE s = :subject")
    List<Teacher> findBySubject(@Param("subject") String subject);
    
    long countByStatus(Teacher.TeacherStatus status);
}
