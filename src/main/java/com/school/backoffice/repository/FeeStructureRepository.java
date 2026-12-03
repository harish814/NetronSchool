package com.school.backoffice.repository;

import com.school.backoffice.model.FeeStructure;
import com.school.backoffice.model.Class;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface FeeStructureRepository extends JpaRepository<FeeStructure, Long> {
    Page<FeeStructure> findByAcademicYearAndStatus(String academicYear, FeeStructure.FeeStructureStatus status, Pageable pageable);
    
    List<FeeStructure> findByClassEntityAndAcademicYearAndStatus(Class classEntity, String academicYear, FeeStructure.FeeStructureStatus status);
    
    List<FeeStructure> findByGradeLevelAndAcademicYearAndStatus(Integer gradeLevel, String academicYear, FeeStructure.FeeStructureStatus status);
    
    @Query("SELECT fs FROM FeeStructure fs WHERE fs.academicYear = :academicYear AND fs.status = :status " +
           "AND (fs.classEntity IS NULL OR fs.classEntity.id = :classId) " +
           "AND (fs.gradeLevel IS NULL OR fs.gradeLevel = :gradeLevel) " +
           "AND fs.applicableFrom <= :now AND (fs.applicableTo IS NULL OR fs.applicableTo >= :now) " +
           "AND fs.isActive = true " +
           "ORDER BY (CASE WHEN fs.classEntity IS NOT NULL THEN 1 ELSE 0 END) DESC, " +
           "(CASE WHEN fs.gradeLevel IS NOT NULL THEN 1 ELSE 0 END) DESC")
    List<FeeStructure> findApplicableStructures(@Param("academicYear") String academicYear,
                                                 @Param("status") FeeStructure.FeeStructureStatus status,
                                                 @Param("classId") Long classId,
                                                 @Param("gradeLevel") Integer gradeLevel,
                                                 @Param("now") LocalDateTime now);
    
    Optional<FeeStructure> findByNameAndAcademicYear(String name, String academicYear);
}
