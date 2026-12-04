package com.school.backoffice.repository;

import com.school.backoffice.model.FeePayment;
import com.school.backoffice.model.Student;
import com.school.backoffice.model.FeeInvoice;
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
public interface FeePaymentRepository extends JpaRepository<FeePayment, Long> {
    Optional<FeePayment> findByReceiptNumber(String receiptNumber);
    
    Page<FeePayment> findByStudentOrderByPaymentDateDesc(Student student, Pageable pageable);
    
    Page<FeePayment> findByInvoiceOrderByPaymentDateDesc(FeeInvoice invoice, Pageable pageable);
    
    List<FeePayment> findByPaymentDateBetween(LocalDate startDate, LocalDate endDate);
    
    List<FeePayment> findByPaymentModeAndPaymentDateBetween(FeePayment.PaymentMode mode, LocalDate startDate, LocalDate endDate);
    
    @Query("SELECT SUM(p.amount) FROM FeePayment p WHERE p.paymentDate BETWEEN :startDate AND :endDate AND p.status = :status")
    BigDecimal getTotalCollected(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate, @Param("status") FeePayment.PaymentStatus status);
    
    @Query("SELECT p.paymentMode, SUM(p.amount), COUNT(p) FROM FeePayment p WHERE p.paymentDate BETWEEN :startDate AND :endDate AND p.status = :status GROUP BY p.paymentMode")
    List<Object[]> getCollectionByMode(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate, @Param("status") FeePayment.PaymentStatus status);
    
    @Query("SELECT COUNT(p) FROM FeePayment p WHERE p.paymentDate = :date AND p.status = :status")
    long countByDateAndStatus(@Param("date") LocalDate date, @Param("status") FeePayment.PaymentStatus status);

    // Missing methods for FeeService
    @Query("SELECT p FROM FeePayment p " +
           "WHERE (:search IS NULL OR p.receiptNumber LIKE %:search% OR p.transactionReference LIKE %:search% " +
           "OR p.student.firstName LIKE %:search% OR p.student.lastName LIKE %:search% OR p.student.email LIKE %:search%) " +
           "ORDER BY p.paymentDate DESC")
    Page<FeePayment> search(@Param("search") String search, Pageable pageable);

    List<FeePayment> findByInvoiceId(Long invoiceId);
    
    List<FeePayment> findByStudentId(Long studentId);

    @Query("SELECT DATE(p.paymentDate), SUM(p.amount), COUNT(p) FROM FeePayment p " +
           "WHERE p.paymentDate BETWEEN :startDate AND :endDate AND p.status = :status " +
           "GROUP BY DATE(p.paymentDate) ORDER BY DATE(p.paymentDate)")
    List<Object[]> getDailyCollection(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate, @Param("status") FeePayment.PaymentStatus status);
}
