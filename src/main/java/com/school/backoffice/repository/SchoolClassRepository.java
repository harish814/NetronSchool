package com.school.backoffice.repository;

import com.school.backoffice.entity.SchoolClazz;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SchoolClazzRepository extends JpaRepository<SchoolClazz, Long> {

    Optional<SchoolClazz> findByCode(String code);
    
    boolean existsByCode(String code);
    
    List<SchoolClazz> findByStatus(SchoolClazz.ClassStatus status);
    
    List<SchoolClazz> findByAcademicYear(String academicYear);
    
    List<SchoolClazz> findByTeacherTeacherId(Long teacherId);

    @Query("SELECT c FROM SchoolClazz c WHERE LOWER(c.name) LIKE LOWER(CONCAT('%', :name, '%')) " +
           "OR LOWER(c.code) LIKE LOWER(CONCAT('%', :name, '%'))")
    List<SchoolClazz> searchByNameOrCode(@Param("name") String name);
    
    long countByTeacherTeacherId(Long teacherId);
}
