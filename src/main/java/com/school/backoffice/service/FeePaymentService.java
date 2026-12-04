package com.school.backoffice.service;

import com.school.backoffice.audit.AuditService;
import com.school.backoffice.model.*;
import com.school.backoffice.repository.*;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.Comparator;

@Service
@RequiredArgsConstructor
@Transactional
public class FeePaymentService {
    private final FeePaymentRepository paymentRepository;
    private final FeeInvoiceRepository invoiceRepository;
    private final FeeInvoiceItemRepository invoiceItemRepository;
    private final StudentRepository studentRepository;
    private final FeeReceiptRepository receiptRepository;
    private final FeeReceiptService receiptService;
    private final AuditService auditService;

    public FeePayment recordPayment(Long invoiceId, @Valid FeePayment payment, User currentUser) {
        FeeInvoice invoice = invoiceRepository.findById(invoiceId)
                .orElseThrow(() -> new EntityNotFoundException("Invoice not found with id: " + invoiceId));
        
        Student student = invoice.getStudent();
        
        payment.setInvoice(invoice);
        payment.setStudent(student);
        payment.setReceiptNumber(generateReceiptNumber());
        payment.setPaymentDate(LocalDate.now());
        payment.setStatus(FeePayment.PaymentStatus.COMPLETED);
        payment.setReceivedBy(currentUser.getId());
        
        FeePayment saved = paymentRepository.save(payment);
        
        allocatePayment(saved, invoice);
        
        recalculateInvoiceAfterPayment(invoice);
        
        receiptService.generateReceipt(saved.getId(), currentUser);
        
        auditService.logAction(currentUser.getId(), "RECORD_PAYMENT", "FeePayment", saved.getId(), null, saved);
        return saved;
    }

    public FeePayment recordPartialPayment(Long invoiceId, BigDecimal amount, FeePayment.PaymentMode mode, 
                                            String transactionRef, User currentUser) {
        FeeInvoice invoice = invoiceRepository.findById(invoiceId)
                .orElseThrow(() -> new EntityNotFoundException("Invoice not found with id: " + invoiceId));
        
        FeePayment payment = FeePayment.builder()
                .invoice(invoice)
                .student(invoice.getStudent())
                .amount(amount)
                .paymentMode(mode)
                .transactionReference(transactionRef)
                .receivedBy(currentUser.getId())
                .build();
        
        return recordPayment(invoiceId, payment, currentUser);
    }

    private void allocatePayment(FeePayment payment, FeeInvoice invoice) {
        BigDecimal remainingAmount = payment.getAmount();
        
        List<FeeInvoiceItem> unpaidItems = invoice.getItems().stream()
                .filter(item -> item.getOutstandingAmount().compareTo(BigDecimal.ZERO) > 0)
                .sorted(Comparator.comparing(FeeInvoiceItem::getPeriodStart))
                .toList();
        
        for (FeeInvoiceItem item : unpaidItems) {
            if (remainingAmount.compareTo(BigDecimal.ZERO) <= 0) break;
            
            BigDecimal itemOutstanding = item.getOutstandingAmount();
            BigDecimal allocationAmount = remainingAmount.min(itemOutstanding);
            
            FeePaymentAllocation allocation = FeePaymentAllocation.builder()
                    .payment(payment)
                    .invoiceItem(item)
                    .allocatedAmount(allocationAmount)
                    .build();
            
            payment.getAllocations().add(allocation);
            
            item.setPaidAmount(item.getPaidAmount().add(allocationAmount));
            if (item.getOutstandingAmount().compareTo(BigDecimal.ZERO) <= 0) {
                item.setIsPaid(true);
            }
            invoiceItemRepository.save(item);
            
            remainingAmount = remainingAmount.subtract(allocationAmount);
        }
        
        paymentRepository.save(payment);
    }

    private void recalculateInvoiceAfterPayment(FeeInvoice invoice) {
        BigDecimal subtotal = invoice.getItems().stream()
                .map(FeeInvoiceItem::getLineTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        BigDecimal concessionTotal = invoice.getConcessions().stream()
                .map(FeeConcession::getConcessionAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        BigDecimal paidTotal = invoice.getPayments().stream()
                .filter(p -> p.getStatus() == FeePayment.PaymentStatus.COMPLETED)
                .map(FeePayment::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        
        invoice.setSubtotal(subtotal);
        invoice.setConcessionAmount(concessionTotal);
        // Fixed: removed taxAmount reference since it doesn't exist in FeeInvoice model
        invoice.setTotalAmount(subtotal.subtract(concessionTotal).add(invoice.getLateFeeAmount() != null ? invoice.getLateFeeAmount() : BigDecimal.ZERO));
        invoice.setPaidAmount(paidTotal);
        invoice.setBalanceAmount(invoice.getTotalAmount().subtract(paidTotal));
        
        if (invoice.getBalanceAmount().compareTo(BigDecimal.ZERO) <= 0) {
            invoice.setStatus(FeeInvoice.Status.PAID);
        } else if (paidTotal.compareTo(BigDecimal.ZERO) > 0) {
            invoice.setStatus(FeeInvoice.Status.PARTIALLY_PAID);
        } else if (invoice.isOverdue()) {
            invoice.setStatus(FeeInvoice.Status.OVERDUE);
        } else {
            invoice.setStatus(FeeInvoice.Status.PENDING);
        }
        
        invoiceRepository.save(invoice);
    }

    public FeePayment getPaymentById(Long id) {
        return paymentRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Payment not found with id: " + id));
    }

    public FeePayment getPaymentByReceiptNumber(String receiptNumber) {
        return paymentRepository.findByReceiptNumber(receiptNumber)
                .orElseThrow(() -> new EntityNotFoundException("Payment not found with receipt number: " + receiptNumber));
    }

    public Page<FeePayment> getPaymentsByStudent(Long studentId, Pageable pageable) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new EntityNotFoundException("Student not found with id: " + studentId));
        return paymentRepository.findByStudentOrderByPaymentDateDesc(student, pageable);
    }

    public Page<FeePayment> getPaymentsByInvoice(Long invoiceId, Pageable pageable) {
        FeeInvoice invoice = invoiceRepository.findById(invoiceId)
                .orElseThrow(() -> new EntityNotFoundException("Invoice not found with id: " + invoiceId));
        return paymentRepository.findByInvoiceOrderByPaymentDateDesc(invoice, pageable);
    }

    public Page<FeePayment> getAllPayments(Pageable pageable) {
        return paymentRepository.findAll(pageable);
    }

    public List<FeePayment> getPaymentsByDateRange(LocalDate startDate, LocalDate endDate) {
        return paymentRepository.findByPaymentDateBetween(startDate, endDate);
    }

    public Map<String, Object> getCollectionReport(LocalDate startDate, LocalDate endDate) {
        BigDecimal totalCollected = paymentRepository.getTotalCollected(startDate, endDate, FeePayment.PaymentStatus.COMPLETED);
        List<Object[]> byMode = paymentRepository.getCollectionByMode(startDate, endDate, FeePayment.PaymentStatus.COMPLETED);
        long transactionCount = paymentRepository.countByDateAndStatus(startDate, FeePayment.PaymentStatus.COMPLETED);
        
        Map<FeePayment.PaymentMode, BigDecimal> modeWise = new HashMap<>();
        Map<FeePayment.PaymentMode, Long> countWise = new HashMap<>();
        
        for (Object[] row : byMode) {
            modeWise.put((FeePayment.PaymentMode) row[0], (BigDecimal) row[1]);
            countWise.put((FeePayment.PaymentMode) row[0], (Long) row[2]);
        }
        
        return Map.of(
            "totalCollected", totalCollected,
            "transactionCount", transactionCount,
            "byMode", modeWise,
            "countByMode", countWise,
            "startDate", startDate,
            "endDate", endDate
        );
    }

    public FeePayment refundPayment(Long paymentId, String reason, User currentUser) {
        FeePayment payment = getPaymentById(paymentId);
        
        if (payment.getStatus() == FeePayment.PaymentStatus.REFUNDED) {
            throw new IllegalStateException("Payment already refunded");
        }
        
        if (payment.getStatus() != FeePayment.PaymentStatus.COMPLETED) {
            throw new IllegalStateException("Only completed payments can be refunded");
        }
        
        payment.setStatus(FeePayment.PaymentStatus.REFUNDED);
        payment.setRefundedBy(currentUser);
        payment.setRefundedAt(LocalDateTime.now());
        payment.setRefundReason(reason);
        
        for (FeePaymentAllocation allocation : payment.getAllocations()) {
            FeeInvoiceItem item = allocation.getInvoiceItem();
            item.setPaidAmount(item.getPaidAmount().subtract(allocation.getAllocatedAmount()));
            item.setIsPaid(false);
            invoiceItemRepository.save(item);
        }
        
        FeePayment saved = paymentRepository.save(payment);
        
        recalculateInvoiceAfterPayment(payment.getInvoice());
        
        auditService.logAction(currentUser.getId(), "REFUND_PAYMENT", "FeePayment", paymentId, payment, saved);
        return saved;
    }

    private String generateReceiptNumber() {
        String prefix = "RCP";
        long count = paymentRepository.count() + 1;
        return String.format("%s-%08d", prefix, count);
    }
}
