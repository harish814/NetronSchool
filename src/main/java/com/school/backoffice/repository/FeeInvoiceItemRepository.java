package com.school.backoffice.repository;

import com.school.backoffice.model.FeeInvoiceItem;
import com.school.backoffice.model.FeeInvoice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FeeInvoiceItemRepository extends JpaRepository<FeeInvoiceItem, Long> {
    List<FeeInvoiceItem> findByInvoiceOrderByPeriodStartAsc(FeeInvoice invoice);
    
    List<FeeInvoiceItem> findByInvoiceAndIsPaidFalse(FeeInvoice invoice);
}
