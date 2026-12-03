package com.school.backoffice.controller;

import com.school.backoffice.model.FeePayment;
import com.school.backoffice.model.User;
import com.school.backoffice.security.CurrentUser;
import com.school.backoffice.service.FeePaymentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/fee-payments")
@RequiredArgsConstructor
@Validated
@CrossOrigin(origins = "*")
public class FeePaymentController {
    private final FeePaymentService paymentService;

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    public ResponseEntity<FeePayment> recordPayment(@RequestParam Long invoiceId, @Valid @RequestBody FeePayment payment, @CurrentUser User currentUser) {
        FeePayment recorded = paymentService.recordPayment(invoiceId, payment, currentUser);
        return new ResponseEntity<>(recorded, HttpStatus.CREATED);
    }

    @PostMapping("/partial")
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    public ResponseEntity<FeePayment> recordPartialPayment(@RequestParam Long invoiceId, @RequestParam BigDecimal amount, @RequestParam FeePayment.PaymentMode mode, @RequestParam(required = false) String transactionRef, @CurrentUser User currentUser) {
        FeePayment recorded = paymentService.recordPartialPayment(invoiceId, amount, mode, transactionRef, currentUser);
        return new ResponseEntity<>(recorded, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF', 'TEACHER')")
    public ResponseEntity<FeePayment> getPaymentById(@PathVariable Long id) {
        return ResponseEntity.ok(paymentService.getPaymentById(id));
    }

    @GetMapping("/receipt/{receiptNumber}")
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF', 'TEACHER')")
    public ResponseEntity<FeePayment> getPaymentByReceiptNumber(@PathVariable String receiptNumber) {
        return ResponseEntity.ok(paymentService.getPaymentByReceiptNumber(receiptNumber));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF', 'TEACHER')")
    public ResponseEntity<Page<FeePayment>> getAllPayments(
            @PageableDefault(size = 20, sort = "paymentDate") Pageable pageable) {
        return ResponseEntity.ok(paymentService.getAllPayments(pageable));
    }

    @GetMapping("/student/{studentId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF', 'TEACHER') or @studentSecurity.isOwner(#studentId, authentication)")
    public ResponseEntity<Page<FeePayment>> getPaymentsByStudent(@PathVariable Long studentId, @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(paymentService.getPaymentsByStudent(studentId, pageable));
    }

    @GetMapping("/invoice/{invoiceId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF', 'TEACHER')")
    public ResponseEntity<Page<FeePayment>> getPaymentsByInvoice(@PathVariable Long invoiceId, @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(paymentService.getPaymentsByInvoice(invoiceId, pageable));
    }

    @GetMapping("/date-range")
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    public ResponseEntity<List<FeePayment>> getPaymentsByDateRange(@RequestParam LocalDate startDate, @RequestParam LocalDate endDate) {
        return ResponseEntity.ok(paymentService.getPaymentsByDateRange(startDate, endDate));
    }

    @GetMapping("/collection-report")
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    public ResponseEntity<Map<String, Object>> getCollectionReport(@RequestParam LocalDate startDate, @RequestParam LocalDate endDate) {
        return ResponseEntity.ok(paymentService.getCollectionReport(startDate, endDate));
    }

    @PostMapping("/{paymentId}/refund")
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    public ResponseEntity<FeePayment> refundPayment(@PathVariable Long paymentId, @RequestParam String reason, @CurrentUser User currentUser) {
        FeePayment refunded = paymentService.refundPayment(paymentId, reason, currentUser);
        return ResponseEntity.ok(refunded);
    }
}
