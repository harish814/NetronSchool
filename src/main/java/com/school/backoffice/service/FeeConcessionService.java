package com.school.backoffice.service;

import com.school.backoffice.audit.AuditService;
import com.school.backoffice.model.*;
import com.school.backoffice.repository.*;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class FeeConcessionService {
    private final FeeConcessionRepository concessionRepository;
    private final StudentRepository studentRepository;
    private final FeeInvoiceRepository invoiceRepository;
    private final AuditService auditService;

    public FeeConcession createConcession(@Valid FeeConcession concession, User currentUser) {
        Student student = studentRepository.findById(concession.getStudent().getId())
                .orElseThrow(() -> new EntityNotFoundException("Student not found"));
        
        concession.setStudent(student);
        concession.setConcessionCode(generateConcessionCode());
        concession.setCreatedAt(LocalDateTime.now());
        
        if (concession.getInvoice() != null) {
            FeeInvoice invoice = invoiceRepository.findById(concession.getInvoice().getId())
                    .orElseThrow(() -> new EntityNotFoundException("Invoice not found"));
            concession.setInvoice(invoice);
        }
        
        FeeConcession saved = concessionRepository.save(concession);
        auditService.logAction(currentUser.getId(), "CREATE", "FeeConcession", saved.getId(), null, saved);
        return saved;
    }

    public FeeConcession getConcessionById(Long id) {
        return concessionRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Concession not found with id: " + id));
    }

    public List<FeeConcession> getConcessionsByStudent(Long studentId) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new EntityNotFoundException("Student not found with id: " + studentId));
        return concessionRepository.findByStudentAndStatus(student, FeeConcession.ConcessionStatus.ACTIVE);
    }

    public FeeConcession updateConcession(Long id, @Valid FeeConcession concessionDetails, User currentUser) {
        FeeConcession concession = getConcessionById(id);
        
        concession.setName(concessionDetails.getName());
        concession.setDescription(concessionDetails.getDescription());
        concession.setType(concessionDetails.getType());
        concession.setConcessionAmount(concessionDetails.getConcessionAmount());
        concession.setConcessionPercentage(concessionDetails.getConcessionPercentage());
        concession.setIsPercentage(concessionDetails.getIsPercentage());
        concession.setMaxAmount(concessionDetails.getMaxAmount());
        concession.setValidFrom(concessionDetails.getValidFrom());
        concession.setValidTo(concessionDetails.getValidTo());
        concession.setStatus(concessionDetails.getStatus());
        concession.setApplicableComponents(concessionDetails.getApplicableComponents());
        concession.setNotes(concessionDetails.getNotes());
        
        FeeConcession saved = concessionRepository.save(concession);
        auditService.logAction(currentUser.getId(), "UPDATE", "FeeConcession", id, null, saved);
        return saved;
    }

    public void revokeConcession(Long id, User currentUser) {
        FeeConcession concession = getConcessionById(id);
        concession.setStatus(FeeConcession.ConcessionStatus.REVOKED);
        concessionRepository.save(concession);
        auditService.logAction(currentUser.getId(), "REVOKE", "FeeConcession", id, concession, null);
    }

    public void expireOldConcessions() {
        List<FeeConcession> expired = concessionRepository.findByStatusAndValidToBefore(
                FeeConcession.ConcessionStatus.ACTIVE, LocalDate.now());
        
        for (FeeConcession concession : expired) {
            concession.setStatus(FeeConcession.ConcessionStatus.EXPIRED);
            concessionRepository.save(concession);
        }
    }

    private String generateConcessionCode() {
        String prefix = "CON";
        long count = concessionRepository.count() + 1;
        return String.format("%s-%06d", prefix, count);
    }
}
