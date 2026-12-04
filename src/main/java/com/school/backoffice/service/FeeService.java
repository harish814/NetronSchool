package com.school.backoffice.service;

import com.school.backoffice.exception.BusinessException;
import com.school.backoffice.model.*;
import com.school.backoffice.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class FeeService {

    private final FeeInvoiceRepository invoiceRepository;
    private final FeePaymentRepository paymentRepository;
    private final FeeComponentRepository componentRepository;
    private final FeeConcessionRepository concessionRepository;
    private final FeeStructureRepository structureRepository;
    private final StudentRepository studentRepository;
    private final ClassRepository classRepository;

    // Invoice operations
    public FeeInvoice createInvoice(FeeInvoice invoice) {
        if (invoiceRepository.existsByInvoiceNumber(invoice.getInvoiceNumber())) {
            throw BusinessException.conflict("Invoice number already exists");
        }
        invoice.calculateTotals();
        return invoiceRepository.save(invoice);
    }

    public FeeInvoice updateInvoice(Long id, FeeInvoice invoiceDetails) {
        FeeInvoice invoice = invoiceRepository.findById(id)
            .orElseThrow(() -> BusinessException.notFound("Invoice not found with id: " + id));

        invoice.setDueDate(invoiceDetails.getDueDate());
        invoice.setNotes(invoiceDetails.getNotes());
        invoice.setItems(invoiceDetails.getItems());
        invoice.getItems().forEach(item -> item.setInvoice(invoice));
        invoice.calculateTotals();

        return invoiceRepository.save(invoice);
    }

    public void deleteInvoice(Long id) {
        FeeInvoice invoice = invoiceRepository.findById(id)
            .orElseThrow(() -> BusinessException.notFound("Invoice not found with id: " + id));
        invoiceRepository.delete(invoice);
    }

    @Transactional(readOnly = true)
    public FeeInvoice getInvoiceById(Long id) {
        return invoiceRepository.findById(id)
            .orElseThrow(() -> BusinessException.notFound("Invoice not found with id: " + id));
    }

    @Transactional(readOnly = true)
    public Page<FeeInvoice> searchInvoices(String search, FeeInvoice.Status status, Pageable pageable) {
        return invoiceRepository.search(search, status, pageable);
    }

    @Transactional(readOnly = true)
    public List<FeeInvoice> getInvoicesByStudent(Long studentId) {
        return invoiceRepository.findByStudentId(studentId);
    }

    @Transactional(readOnly = true)
    public List<FeeInvoice> getOverdueInvoices() {
        return invoiceRepository.findOverdueInvoices(LocalDate.now(), 
            List.of(FeeInvoice.Status.PENDING, FeeInvoice.Status.PARTIALLY_PAID));
    }

    // Payment operations
    public FeePayment recordPayment(FeePayment payment) {
        if (paymentRepository.existsByReceiptNumber(payment.getReceiptNumber())) {
            throw BusinessException.conflict("Receipt number already exists");
        }

        FeeInvoice invoice = invoiceRepository.findById(payment.getInvoice().getId())
            .orElseThrow(() -> BusinessException.notFound("Invoice not found"));

        payment.setInvoice(invoice);
        payment.setStudent(invoice.getStudent());
        payment.setPaymentDate(LocalDate.now());
        payment.setStatus(FeePayment.PaymentStatus.COMPLETED);

        FeePayment savedPayment = paymentRepository.save(payment);

        // Update invoice paid amount
        invoice.setPaidAmount(invoice.getPaidAmount().add(payment.getAmount()));
        invoice.calculateTotals();
        invoiceRepository.save(invoice);

        return savedPayment;
    }

    public void deletePayment(Long id) {
        FeePayment payment = paymentRepository.findById(id)
            .orElseThrow(() -> BusinessException.notFound("Payment not found with id: " + id));

        FeeInvoice invoice = payment.getInvoice();
        invoice.setPaidAmount(invoice.getPaidAmount().subtract(payment.getAmount()));
        invoice.calculateTotals();
        invoiceRepository.save(invoice);

        paymentRepository.delete(payment);
    }

    @Transactional(readOnly = true)
    public Page<FeePayment> searchPayments(String search, Pageable pageable) {
        return paymentRepository.search(search, pageable);
    }

    @Transactional(readOnly = true)
    public List<FeePayment> getPaymentsByInvoice(Long invoiceId) {
        return paymentRepository.findByInvoiceId(invoiceId);
    }

    @Transactional(readOnly = true)
    public List<FeePayment> getPaymentsByStudent(Long studentId) {
        return paymentRepository.findByStudentId(studentId);
    }

    // Collection Report
    @Transactional(readOnly = true)
    public CollectionReport getCollectionReport(LocalDate startDate, LocalDate endDate) {
        BigDecimal totalCollected = paymentRepository.getTotalCollected(startDate, endDate, FeePayment.PaymentStatus.COMPLETED);
        List<Object[]> byMode = paymentRepository.getCollectionByMode(startDate, endDate, FeePayment.PaymentStatus.COMPLETED);
        
        // Calculate transaction count by summing up counts from byMode
        Long transactionCount = byMode.stream()
            .map(row -> (Long) row[2])
            .reduce(0L, Long::sum);

        // Get daily collection data
        List<Object[]> daily = paymentRepository.getDailyCollection(startDate, endDate);

        return new CollectionReport(
            totalCollected != null ? totalCollected : BigDecimal.ZERO,
            transactionCount != null ? transactionCount : 0L,
            byMode,
            daily
        );
    }

    // Fee Components
    public FeeComponent createComponent(FeeComponent component) {
        return componentRepository.save(component);
    }

    public FeeComponent updateComponent(Long id, FeeComponent componentDetails) {
        FeeComponent component = componentRepository.findById(id)
            .orElseThrow(() -> BusinessException.notFound("Fee component not found with id: " + id));
        component.setName(componentDetails.getName());
        component.setDescription(componentDetails.getDescription());
        component.setType(componentDetails.getType());
        component.setDefaultAmount(componentDetails.getDefaultAmount());
        component.setActive(componentDetails.getActive());
        component.setMandatory(componentDetails.getMandatory());
        component.setDisplayOrder(componentDetails.getDisplayOrder());
        return componentRepository.save(component);
    }

    public void deleteComponent(Long id) {
        componentRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public List<FeeComponent> getAllComponents() {
        return componentRepository.findAll();
    }

    @Transactional(readOnly = true)
    public List<FeeComponent> getActiveComponents() {
        return componentRepository.findByIsActiveTrue();
    }

    // Fee Concessions
    public FeeConcession createConcession(FeeConcession concession) {
        return concessionRepository.save(concession);
    }

    public FeeConcession updateConcession(Long id, FeeConcession concessionDetails) {
        FeeConcession concession = concessionRepository.findById(id)
            .orElseThrow(() -> BusinessException.notFound("Concession not found with id: " + id));
        concession.setType(concessionDetails.getType());
        concession.setDiscountPercentage(concessionDetails.getDiscountPercentage());
        concession.setDiscountAmount(concessionDetails.getDiscountAmount());
        concession.setValidFrom(concessionDetails.getValidFrom());
        concession.setValidTo(concessionDetails.getValidTo());
        concession.setStatus(concessionDetails.getStatus());
        concession.setReason(concessionDetails.getReason());
        concession.setApprovedBy(concessionDetails.getApprovedBy());
        return concessionRepository.save(concession);
    }

    public void deleteConcession(Long id) {
        concessionRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public List<FeeConcession> getConcessionsByStudent(Long studentId) {
        return concessionRepository.findByStudentId(studentId);
    }

    // Fee Structures
    public FeeStructure createStructure(FeeStructure structure) {
        return structureRepository.save(structure);
    }

    public FeeStructure updateStructure(Long id, FeeStructure structureDetails) {
        FeeStructure structure = structureRepository.findById(id)
            .orElseThrow(() -> BusinessException.notFound("Fee structure not found with id: " + id));
        structure.setName(structureDetails.getName());
        structure.setClassEntity(structureDetails.getClassEntity());
        structure.setAcademicYear(structureDetails.getAcademicYear());
        structure.setItems(structureDetails.getItems());
        structure.getItems().forEach(item -> item.setFeeStructure(structure));
        structure.calculateTotal();
        return structureRepository.save(structure);
    }

    public void deleteStructure(Long id) {
        structureRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public Optional<FeeStructure> getActiveStructureForClass(Long classId, String academicYear) {
        return structureRepository.findByClassIdAndAcademicYearAndIsActiveTrue(classId, academicYear);
    }

    @Transactional(readOnly = true)
    public List<FeeStructure> getStructuresByClass(Long classId) {
        return structureRepository.findByClassId(classId);
    }

    public record CollectionReport(
        BigDecimal totalCollected,
        Long transactionCount,
        List<Object[]> byMode,
        List<Object[]> dailyCollection
    ) {}
}
