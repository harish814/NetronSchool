package com.school.backoffice.controller;

import com.school.backoffice.model.FeeInvoice;
import com.school.backoffice.model.User;
import com.school.backoffice.security.CurrentUser;
import com.school.backoffice.service.FeeInvoiceService;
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

import java.util.List;

@RestController
@RequestMapping("/api/fee-invoices")
@RequiredArgsConstructor
@Validated
@CrossOrigin(origins = "*")
public class FeeInvoiceController {
    private final FeeInvoiceService invoiceService;

    @PostMapping("/generate")
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    public ResponseEntity<FeeInvoice> generateInvoice(@RequestParam Long studentId, @RequestParam String academicYear, @CurrentUser User currentUser) {
        FeeInvoice invoice = invoiceService.generateInvoiceForStudent(studentId, academicYear, currentUser);
        return new ResponseEntity<>(invoice, HttpStatus.CREATED);
    }

    @PostMapping("/bulk-generate")
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    public ResponseEntity<List<FeeInvoice>> bulkGenerateInvoices(@RequestParam String academicYear, @RequestParam(required = false) Long classId, @CurrentUser User currentUser) {
        List<FeeInvoice> invoices = invoiceService.bulkGenerateInvoices(academicYear, classId, currentUser);
        return new ResponseEntity<>(invoices, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF', 'TEACHER')")
    public ResponseEntity<FeeInvoice> getInvoiceById(@PathVariable Long id) {
        return ResponseEntity.ok(invoiceService.getInvoiceById(id));
    }

    @GetMapping("/number/{invoiceNumber}")
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF', 'TEACHER')")
    public ResponseEntity<FeeInvoice> getInvoiceByNumber(@PathVariable String invoiceNumber) {
        return ResponseEntity.ok(invoiceService.getInvoiceByNumber(invoiceNumber));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF', 'TEACHER')")
    public ResponseEntity<Page<FeeInvoice>> getAllInvoices(
            @PageableDefault(size = 20, sort = "invoiceDate") Pageable pageable) {
        return ResponseEntity.ok(invoiceService.getAllInvoices(pageable));
    }

    @GetMapping("/student/{studentId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF', 'TEACHER') or @studentSecurity.isOwner(#studentId, authentication)")
    public ResponseEntity<Page<FeeInvoice>> getInvoicesByStudent(@PathVariable Long studentId, @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(invoiceService.getInvoicesByStudent(studentId, pageable));
    }

    @GetMapping("/class/{classId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF', 'TEACHER')")
    public ResponseEntity<Page<FeeInvoice>> getInvoicesByClass(@PathVariable Long classId, @RequestParam String academicYear, @RequestParam(required = false) FeeInvoice.InvoiceStatus status, @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(invoiceService.getInvoicesByClass(classId, academicYear, status, pageable));
    }

    @GetMapping("/student/{studentId}/pending")
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF', 'TEACHER') or @studentSecurity.isOwner(#studentId, authentication)")
    public ResponseEntity<List<FeeInvoice>> getPendingInvoicesByStudent(@PathVariable Long studentId) {
        return ResponseEntity.ok(invoiceService.getPendingInvoicesByStudent(studentId));
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    public ResponseEntity<FeeInvoice> updateInvoiceStatus(@PathVariable Long id, @RequestParam FeeInvoice.InvoiceStatus status, @CurrentUser User currentUser) {
        FeeInvoice updated = invoiceService.updateInvoiceStatus(id, status, currentUser);
        return ResponseEntity.ok(updated);
    }

    @PostMapping("/{id}/recalculate")
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    public ResponseEntity<Void> recalculateInvoice(@PathVariable Long id) {
        invoiceService.recalculateInvoice(id);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/apply-late-fees")
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    public ResponseEntity<Void> applyLateFees() {
        invoiceService.applyLateFees();
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> cancelInvoice(@PathVariable Long id, @RequestParam String reason, @CurrentUser User currentUser) {
        invoiceService.cancelInvoice(id, reason, currentUser);
        return ResponseEntity.noContent().build();
    }
}
