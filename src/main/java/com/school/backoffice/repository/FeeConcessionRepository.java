package com.school.backoffice.repository;

import com.school.backoffice.model.FeeConcession;
import com.school.backoffice.model.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface FeeConcessionRepository extends JpaRepository<FeeConcession, Long> {
    Optional<FeeConcession> findByConcessionCode(String concessionCode);
    
    List<FeeConcession> findByStudentAndStatus(Student student, FeeConcession.ConcessionStatus status);
    
    List<FeeConcession> findByStudentAndValidFromBeforeAndValidToAfter(Student student, LocalDate date);
    
    List<FeeConcession> findByStatusAndValidToBefore(FeeConcession.ConcessionStatus status, LocalDate date);
    
    List<FeeConcession> findByTypeAndStatus(FeeConcession.ConcessionType type, FeeConcession.ConcessionStatus status);
}
