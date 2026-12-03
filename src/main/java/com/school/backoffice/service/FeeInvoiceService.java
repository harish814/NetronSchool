package com.school.backoffice.service;

import com.school.backoffice.model.*;
import com.school.backoffice.repository.*;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class FeeInvoiceService {
    private final FeeInvoiceRepository invoiceRepository;
    private final FeeInvoiceItemRepository invoiceItemRepository;
    private final FeeStructureRepository structureRepository;
    private final FeeComponentRepository componentRepository;
    private final StudentRepository studentRepository;
    private final ClassRepository classRepository;
    private final FeeConcessionRepository concessionRepository;
    private final FeePaymentService paymentService;
    private final AuditService auditService;

    public FeeInvoice generateInvoiceForStudent(Long studentId, String academicYear, User currentUser) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new EntityNotFoundException("Student not found with id: " + studentId));
        
        Class studentClass = student.getClasses().stream()
                .filter(c -> c.getAcademicYear().equals(academicYear))
                .findFirst()
                .orElse(null);
        
        List<FeeStructure> structures = structureRepository.findApplicableStructures(
                academicYear, FeeStructure.FeeStructureStatus.ACTIVE,
                studentClass != null ? studentClass.getId() : null,
                studentClass != null ? studentClass.getGradeLevel() : null,
                LocalDateTime.now());
        
        if (structures.isEmpty()) {
            throw new IllegalStateException("No active fee structure found for student");
        }
        
        // Use the most specific structure (class-level > grade-level > general)
        FeeStructure structure = structures.get(0);
        
        return generateInvoiceFromStructure(student, structure, academicYear, currentUser);
    }

    public FeeInvoice generateInvoiceFromStructure(Student student, FeeStructure structure, String academicYear, User currentUser) {
        // Check if invoice already exists
        Optional<FeeInvoice> existing = invoiceRepository.findByStudentAndAcademicYearAndStructure(student, academicYear, structure);
        if (existing.isPresent()) {
            throw new IllegalStateException("Invoice already exists for this student and structure");
        }
        
        FeeInvoice invoice = FeeInvoice.builder()
                .invoiceNumber(generateInvoiceNumber())
                .student(student)
                .classEntity(student.getClasses().stream()
                        .filter(c -> c.getAcademicYear().equals(academicYear))
                        .findFirst()
                        .orElse(null))
                .academicYear(academicYear)
                .invoiceDate(LocalDate.now())
                .dueDate(calculateDueDate(structure))
                .status(FeeInvoice.InvoiceStatus.PENDING)
                .currency(structure.getCurrency())
                .generatedBy(currentUser)
                .build();
        
        // Create invoice items from structure components
        BigDecimal subtotal = BigDecimal.ZERO;
        for (FeeComponent component : structure.getComponents()) {
            FeeInvoiceItem item = FeeInvoiceItem.builder()
                    .invoice(invoice)
                    .feeComponent(component)
                    .componentName(component.getName())
                    .componentType(component.getType())
                    .amount(component.getAmount())
                    .quantity(1)
                    .description(component.getDescription())
                    .periodStart(LocalDate.now())
                    .periodEnd(calculatePeriodEnd(component, LocalDate.now()))
                    .build();
            
            invoice.getItems().add(item);
            subtotal = subtotal.add(item.getLineTotal());
        }
        
        invoice.setSubtotal(subtotal);
        invoice.setTotalAmount(subtotal);
        invoice.setBalanceAmount(subtotal);
        
        // Apply concessions
        applyConcessions(invoice, student);
        
        FeeInvoice saved = invoiceRepository.save(invoice);
        auditService.logAction(currentUser.getId(), "GENERATE_INVOICE", "FeeInvoice", saved.getId(), null, saved);
        return saved;
    }

    public List<FeeInvoice> bulkGenerateInvoices(String academicYear, Long classId, User currentUser) {
        List<Student> students;
        if (classId != null) {
            Class clazz = classRepository.findById(classId)
                    .orElseThrow(() -> new EntityNotFoundException("Class not found with id: " + classId));
            students = new ArrayList<>(clazz.getStudents());
        } else {
            students = studentRepository.findAll();
        }
        
        List<FeeInvoice> generated = new ArrayList<>();
        for (Student student : students) {
            try {
                FeeInvoice invoice = generateInvoiceForStudent(student.getId(), academicYear, currentUser);
                generated.add(invoice);
            } catch (Exception e) {
                // Log error but continue with other students
                auditService.logAction(currentUser.getId(), "BULK_GENERATE_FAILED", "FeeInvoice", student.getId(), null, e.getMessage());
            }
        }
        return generated;
    }

    public FeeInvoice getInvoiceById(Long id) {
        return invoiceRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Fee invoice not found with id: " + id));
    }

    public FeeInvoice getInvoiceByNumber(String invoiceNumber) {
        return invoiceRepository.findByInvoiceNumber(invoiceNumber)
                .orElseThrow(() -> new EntityNotFoundException("Fee invoice not found with number: " + invoiceNumber));
    }

    public Page<FeeInvoice> getInvoicesByStudent(Long studentId, Pageable pageable) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new EntityNotFoundException("Student not found with id: " + studentId));
        return invoiceRepository.findByStudentOrderByInvoiceDateDesc(student, pageable);
    }

    public Page<FeeInvoice> getInvoicesByClass(Long classId, String academicYear, FeeInvoice.InvoiceStatus status, Pageable pageable) {
        Class clazz = classRepository.findById(classId)
                .orElseThrow(() -> new EntityNotFoundException("Class not found with id: " + classId));
        return invoiceRepository.findByClassEntityAndAcademicYearAndStatus(clazz, academicYear, status, pageable);
    }

    public List<FeeInvoice> getPendingInvoicesByStudent(Long studentId) {
        return invoiceRepository.findPendingInvoicesByStudent(studentId, 
                List.of(FeeInvoice.InvoiceStatus.PENDING, FeeInvoice.InvoiceStatus.PARTIALLY_PAID, FeeInvoice.InvoiceStatus.OVERDUE));
    }

    public FeeInvoice updateInvoiceStatus(Long id, FeeInvoice.InvoiceStatus status, User currentUser) {
        FeeInvoice invoice = getInvoiceById(id);
        FeeInvoice.InvoiceStatus oldStatus = invoice.getStatus();
        invoice.setStatus(status);
        invoice.setUpdatedAt(LocalDateTime.now());
        
        FeeInvoice saved = invoiceRepository.save(invoice);
        auditService.logAction(currentUser.getId(), "STATUS_CHANGE", "FeeInvoice", id, "Status: " + oldStatus, "Status: " + status);
        return saved;
    }

    public void recalculateInvoice(Long id) {
        FeeInvoice invoice = getInvoiceById(id);
        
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
        invoice.setTotalAmount(subtotal.subtract(concessionTotal).add(invoice.getLateFeeAmount()).add(invoice.getTaxAmount()));
        invoice.setPaidAmount(paidTotal);
        invoice.setBalanceAmount(invoice.getTotalAmount().subtract(paidTotal));
        
        // Update status based on payment
        if (invoice.getBalanceAmount().compareTo(BigDecimal.ZERO) <= 0) {
            invoice.setStatus(FeeInvoice.InvoiceStatus.PAID);
        } else if (paidTotal.compareTo(BigDecimal.ZERO) > 0) {
            invoice.setStatus(FeeInvoice.InvoiceStatus.PARTIALLY_PAID);
        } else if (invoice.isOverdue()) {
            invoice.setStatus(FeeInvoice.InvoiceStatus.OVERDUE);
        } else {
            invoice.setStatus(FeeInvoice.InvoiceStatus.PENDING);
        }
        
        invoiceRepository.save(invoice);
    }

    public void applyLateFees() {
        List<FeeInvoice> overdueInvoices = invoiceRepository.findByStatusAndDueDateBefore(
                FeeInvoice.InvoiceStatus.PENDING, LocalDate.now());
        overdueInvoices.addAll(invoiceRepository.findByStatusAndDueDateBefore(
                FeeInvoice.InvoiceStatus.PARTIALLY_PAID, LocalDate.now()));
        
        for (FeeInvoice invoice : overdueInvoices) {
            if (invoice.getLateFeeAmount().compareTo(BigDecimal.ZERO) == 0) {
                BigDecimal lateFee = calculateLateFee(invoice);
                if (lateFee.compareTo(BigDecimal.ZERO) > 0) {
                    invoice.setLateFeeAmount(lateFee);
                    invoice.setTotalAmount(invoice.getTotalAmount().add(lateFee));
                    invoice.setBalanceAmount(invoice.getBalanceAmount().add(lateFee));
                    invoice.setStatus(FeeInvoice.InvoiceStatus.OVERDUE);
                    invoiceRepository.save(invoice);
                }
            }
        }
    }

    private void applyConcessions(FeeInvoice invoice, Student student) {
        List<FeeConcession> concessions = concessionRepository.findByStudentAndValidFromBeforeAndValidToAfter(student, LocalDate.now());
        
        for (FeeConcession concession : concessions) {
            if (concession.isValidForDate(LocalDate.now())) {
                BigDecimal concessionAmt = BigDecimal.ZERO;
                
                if (concession.getInvoice() == null || concession.getInvoice().getId().equals(invoice.getId())) {
                    // Apply to applicable items
                    for (FeeInvoiceItem item : invoice.getItems()) {
                        if (isComponentApplicable(concession, item.getComponentType())) {
                            concessionAmt = concessionAmt.add(concession.calculateConcession(item.getLineTotal()));
                        }
                    }
                    
                    if (concessionAmt.compareTo(BigDecimal.ZERO) > 0) {
                        invoice.getConcessions().add(concession);
                        invoice.setConcessionAmount(invoice.getConcessionAmount().add(concessionAmt));
                    }
                }
            }
        }
        
        invoice.setTotalAmount(invoice.getSubtotal().subtract(invoice.getConcessionAmount()).add(invoice.getTaxAmount()));
        invoice.setBalanceAmount(invoice.getTotalAmount());
    }

    private boolean isComponentApplicable(FeeConcession concession, FeeComponent.FeeComponentType componentType) {
        if (concession.getApplicableComponents() == null || concession.getApplicableComponents().isEmpty()) {
            return true; // Applies to all components
        }
        // Parse JSON array and check
        try {
            List<String> components = new com.fasterxml.jackson.databind.ObjectMapper()
                    .readValue(concession.getApplicableComponents(), List.class);
            return components.contains(componentType.name());
        } catch (Exception e) {
            return true;
        }
    }

    private BigDecimal calculateLateFee(FeeInvoice invoice) {
        // Calculate based on structure components' late fee settings
        BigDecimal totalLateFee = BigDecimal.ZERO;
        
        for (FeeInvoiceItem item : invoice.getItems()) {
            FeeComponent component = item.getFeeComponent();
            BigDecimal itemLateFee = BigDecimal.ZERO;
            
            if (component.getLateFeePercentage() != null) {
                itemLateFee = item.getLineTotal().multiply(component.getLateFeePercentage()).divide(BigDecimal.valueOf(100));
            }
            if (component.getLateFeeFixedAmount() != null) {
                itemLateFee = itemLateFee.add(component.getLateFeeFixedAmount());
            }
            
            totalLateFee = totalLateFee.add(itemLateFee);
        }
        
        return totalLateFee;
    }

    private LocalDate calculateDueDate(FeeStructure structure) {
        // Default to 15 days from now, or use component due dates
        return LocalDate.now().plusDays(15);
    }

    private LocalDate calculatePeriodEnd(FeeComponent component, LocalDate start) {
        return switch (component.getFrequency()) {
            case MONTHLY -> start.plusMonths(1).minusDays(1);
            case QUARTERLY -> start.plusMonths(3).minusDays(1);
            case HALF_YEARLY -> start.plusMonths(6).minusDays(1);
            case YEARLY -> start.plusYears(1).minusDays(1);
            case PER_SEMESTER -> start.plusMonths(6).minusDays(1);
            default -> start.plusMonths(1).minusDays(1);
        };
    }

    private String generateInvoiceNumber() {
        String prefix = "INV";
        long count = invoiceRepository.count() + 1;
        return String.format("%s-%08d", prefix, count);
    }

    // Add this method to FeeInvoiceService class
    public Optional<FeeInvoice> findByStudentAndAcademicYearAndStructure(Student student, String academicYear, FeeStructure structure) {
        return invoiceRepository.findByStudentAndAcademicYearAndStructure(student, academicYear, structure);
    }
    
    public void cancelInvoice(Long id, String reason, User currentUser) {
        FeeInvoice invoice = getInvoiceById(id);
        invoice.setStatus(FeeInvoice.InvoiceStatus.CANCELLED);
        invoice.setCancelledBy(currentUser);
        invoice.setCancelledAt(LocalDateTime.now());
        invoice.setCancellationReason(reason);
        invoiceRepository.save(invoice);
        auditService.logAction(currentUser.getId(), "CANCEL", "FeeInvoice", id, invoice, null);
    }
    
    public Page<FeeInvoice> getAllInvoices(Pageable pageable) {
        return invoiceRepository.findAll(pageable);
    }
}
