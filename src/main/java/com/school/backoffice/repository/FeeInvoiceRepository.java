package com.school.backoffice.repository;

import com.school.backoffice.model.FeeInvoice;
import com.school.backoffice.model.Student;
import com.school.backoffice.model.Clazz;
import com.school.backoffice.model.FeeStructure;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface FeeInvoiceRepository extends JpaRepository<FeeInvoice, Long> {
    Optional<FeeInvoice> findByInvoiceNumber(String invoiceNumber);
    
    Page<FeeInvoice> findByStudentOrderByInvoiceDateDesc(Student student, Pageable pageable);
    
    Page<FeeInvoice> findByClassEntityAndAcademicYearAndStatus(Clazz classEntity, String academicYear, FeeInvoice.Status status, Pageable pageable);
    
    List<FeeInvoice> findByStudentAndStatus(Student student, FeeInvoice.Status status);
    
    List<FeeInvoice> findByStatusAndDueDateBefore(FeeInvoice.Status status, LocalDate date);
    
    List<FeeInvoice> findByAcademicYearAndStatus(String academicYear, FeeInvoice.Status status);
    
    @Query("SELECT i FROM FeeInvoice i WHERE i.student.id = :studentId AND i.status IN :statuses ORDER BY i.dueDate ASC")
    List<FeeInvoice> findPendingInvoicesByStudent(@Param("studentId") Long studentId, @Param("statuses") List<FeeInvoice.Status> statuses);
    
    @Query("SELECT COUNT(i) FROM FeeInvoice i WHERE i.status = :status")
    long countByStatus(FeeInvoice.Status status);
    
    @Query("SELECT SUM(i.balanceAmount) FROM FeeInvoice i WHERE i.status IN :statuses")
    BigDecimal getTotalOutstanding(@Param("statuses") List<FeeInvoice.Status> statuses);

    @Query("SELECT i FROM FeeInvoice i WHERE i.student = :student AND i.academicYear = :academicYear AND i.classEntity = :structure.classEntity")
    Optional<FeeInvoice> findByStudentAndAcademicYearAndStructure(@Param("student") Student student, @Param("academicYear") String academicYear, @Param("structure") FeeStructure structure);

    // Search method for FeeController
    @Query(value = "SELECT i FROM FeeInvoice i " +
           "WHERE (:search IS NULL OR i.invoiceNumber LIKE %:search% OR i.student.firstName LIKE %:search% OR i.student.lastName LIKE %:search% OR i.student.email LIKE %:search%) " +
           "AND (:status IS NULL OR i.status = :status) " +
           "ORDER BY i.invoiceDate DESC")
    Page<FeeInvoice> search(@Param("search") String search, @Param("status") FeeInvoice.Status status, Pageable pageable);

    List<FeeInvoice> findOverdueInvoices(LocalDate date, List<FeeInvoice.Status> statuses);
    
    List<FeeInvoice> findByStudentId(Long studentId);
}
