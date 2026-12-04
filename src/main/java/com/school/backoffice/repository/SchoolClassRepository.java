package com.school.backoffice.repository;

import com.school.backoffice.entity.SchoolClass;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SchoolClassRepository extends JpaRepository<SchoolClass, Long> {

    Optional<SchoolClass> findByCode(String code);
    
    boolean existsByCode(String code);
    
    List<SchoolClass> findByStatus(SchoolClass.ClassStatus status);
    
    List<SchoolClass> findByAcademicYear(String academicYear);
    
    List<SchoolClass> findByTeacherTeacherId(Long teacherId);

    @Query("SELECT c FROM SchoolClass c WHERE LOWER(c.name) LIKE LOWER(CONCAT('%', :name, '%')) " +
           "OR LOWER(c.code) LIKE LOWER(CONCAT('%', :name, '%'))")
    List<SchoolClass> searchByNameOrCode(@Param("name") String name);
    
    long countByTeacherTeacherId(Long teacherId);
}
