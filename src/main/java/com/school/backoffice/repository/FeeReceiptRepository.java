package com.school.backoffice.repository;

import com.school.backoffice.model.FeeReceipt;
import com.school.backoffice.model.FeePayment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface FeeReceiptRepository extends JpaRepository<FeeReceipt, Long> {
    Optional<FeeReceipt> findByReceiptNumber(String receiptNumber);
    
    Optional<FeeReceipt> findByPayment(FeePayment payment);
    
    boolean existsByPayment(FeePayment payment);
}
