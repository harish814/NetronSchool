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
import org.springframework.validation.annotation.Validated;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Validated
@Transactional
public class FeeStructureService {
    private final FeeStructureRepository structureRepository;
    private final FeeComponentRepository componentRepository;
    private final ClassRepository classRepository;
    private final AuditService auditService;

    public FeeStructure createStructure(@Valid FeeStructure structure, User currentUser) {
        structure.setCreatedBy(currentUser);
        structure.setCreatedAt(LocalDateTime.now());
        FeeStructure saved = structureRepository.save(structure);
        auditService.logAction(currentUser.getId(), "CREATE", "FeeStructure", saved.getId(), null, saved);
        return saved;
    }

    public FeeStructure getStructureById(Long id) {
        return structureRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Fee structure not found with id: " + id));
    }

    public Page<FeeStructure> getAllStructures(Pageable pageable) {
        return structureRepository.findAll(pageable);
    }

    public Page<FeeStructure> getStructuresByAcademicYear(String academicYear, FeeStructure.FeeStructureStatus status, Pageable pageable) {
        return structureRepository.findByAcademicYearAndStatus(academicYear, status, pageable);
    }

    public List<FeeStructure> getApplicableStructures(String academicYear, Long classId, Integer gradeLevel) {
        return structureRepository.findApplicableStructures(academicYear, FeeStructure.FeeStructureStatus.ACTIVE, classId, gradeLevel, LocalDateTime.now());
    }

    public FeeStructure updateStructure(Long id, @Valid FeeStructure structureDetails, User currentUser) {
        FeeStructure structure = getStructureById(id);
        FeeStructure oldStructure = cloneStructure(structure);
        
        structure.setName(structureDetails.getName());
        structure.setDescription(structureDetails.getDescription());
        structure.setAcademicYear(structureDetails.getAcademicYear());
        structure.setClassEntity(structureDetails.getClassEntity());
        structure.setGradeLevel(structureDetails.getGradeLevel());
        structure.setStatus(structureDetails.getStatus());
        structure.setIsActive(structureDetails.getIsActive());
        structure.setApplicableFrom(structureDetails.getApplicableFrom());
        structure.setApplicableTo(structureDetails.getApplicableTo());
        structure.setUpdatedAt(LocalDateTime.now());
        
        FeeStructure saved = structureRepository.save(structure);
        auditService.logAction(currentUser.getId(), "UPDATE", "FeeStructure", id, oldStructure, saved);
        return saved;
    }

    public FeeStructure updateStructureStatus(Long id, FeeStructure.FeeStructureStatus status, User currentUser) {
        FeeStructure structure = getStructureById(id);
        FeeStructure.FeeStructureStatus oldStatus = structure.getStatus();
        structure.setStatus(status);
        structure.setUpdatedAt(LocalDateTime.now());
        
        if (status == FeeStructure.FeeStructureStatus.ACTIVE) {
            structure.setApprovedBy(currentUser);
            structure.setApprovedAt(LocalDateTime.now());
        }
        
        FeeStructure saved = structureRepository.save(structure);
        auditService.logAction(currentUser.getId(), "STATUS_CHANGE", "FeeStructure", id, "Status: " + oldStatus, "Status: " + status);
        return saved;
    }

    public FeeComponent addComponent(Long structureId, @Valid FeeComponent component, User currentUser) {
        FeeStructure structure = getStructureById(structureId);
        component.setFeeStructure(structure);
        FeeComponent saved = componentRepository.save(component);
        recalculateTotalAmount(structure);
        auditService.logAction(currentUser.getId(), "ADD_COMPONENT", "FeeStructure", structureId, null, saved);
        return saved;
    }

    public void removeComponent(Long structureId, Long componentId, User currentUser) {
        FeeComponent component = componentRepository.findById(componentId)
                .orElseThrow(() -> new EntityNotFoundException("Fee component not found with id: " + componentId));
        
        if (!component.getFeeStructure().getId().equals(structureId)) {
            throw new IllegalArgumentException("Component does not belong to this structure");
        }
        
        componentRepository.delete(component);
        FeeStructure structure = getStructureById(structureId);
        recalculateTotalAmount(structure);
        auditService.logAction(currentUser.getId(), "REMOVE_COMPONENT", "FeeStructure", structureId, component, null);
    }

    public void reorderComponents(Long structureId, List<Long> componentIdsInOrder, User currentUser) {
        for (int i = 0; i < componentIdsInOrder.size(); i++) {
            final int displayOrder = i; // Create effectively final variable for lambda
            FeeComponent component = componentRepository.findById(componentIdsInOrder.get(i))
                    .orElseThrow(() -> new EntityNotFoundException("Fee component not found with id: " + componentIdsInOrder.get(displayOrder)));
            component.setDisplayOrder(displayOrder);
            componentRepository.save(component);
        }
        auditService.logAction(currentUser.getId(), "REORDER_COMPONENTS", "FeeStructure", structureId, null, componentIdsInOrder);
    }

    public FeeStructure cloneStructure(Long structureId, String newAcademicYear, User currentUser) {
        FeeStructure original = getStructureById(structureId);
        FeeStructure clone = cloneStructure(original);
        clone.setAcademicYear(newAcademicYear);
        clone.setName(original.getName() + " - " + newAcademicYear);
        clone.setStatus(FeeStructure.FeeStructureStatus.DRAFT);
        clone.setCreatedBy(currentUser);
        clone.setCreatedAt(LocalDateTime.now());
        clone.setApprovedBy(null);
        clone.setApprovedAt(null);
        
        FeeStructure saved = structureRepository.save(clone);
        
        // Clone components
        for (FeeComponent component : original.getComponents()) {
            FeeComponent newComponent = cloneComponent(component, saved);
            componentRepository.save(newComponent);
            saved.getComponents().add(newComponent);
        }
        
        recalculateTotalAmount(saved);
        structureRepository.save(saved);
        auditService.logAction(currentUser.getId(), "CLONE", "FeeStructure", structureId, original, saved);
        return saved;
    }

    private void recalculateTotalAmount(FeeStructure structure) {
        BigDecimal total = structure.getComponents().stream()
                .map(FeeComponent::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        structure.setTotalAmount(total);
        structureRepository.save(structure);
    }

    private FeeStructure cloneStructure(FeeStructure original) {
        FeeStructure clone = new FeeStructure();
        clone.setName(original.getName());
        clone.setDescription(original.getDescription());
        clone.setAcademicYear(original.getAcademicYear());
        clone.setClassEntity(original.getClassEntity());
        clone.setGradeLevel(original.getGradeLevel());
        clone.setIsActive(original.getIsActive());
        clone.setApplicableFrom(original.getApplicableFrom());
        clone.setApplicableTo(original.getApplicableTo());
        clone.setCurrency(original.getCurrency());
        return clone;
    }

    private FeeComponent cloneComponent(FeeComponent original, FeeStructure newStructure) {
        FeeComponent clone = new FeeComponent();
        clone.setName(original.getName());
        clone.setDescription(original.getDescription());
        clone.setType(original.getType());
        clone.setAmount(original.getAmount());
        clone.setFrequency(original.getFrequency());
        clone.setIsMandatory(original.getIsMandatory());
        clone.setIsRefundable(original.getIsRefundable());
        clone.setDisplayOrder(original.getDisplayOrder());
        clone.setDueDayOfMonth(original.getDueDayOfMonth());
        clone.setGracePeriodDays(original.getGracePeriodDays());
        clone.setLateFeePercentage(original.getLateFeePercentage());
        clone.setLateFeeFixedAmount(original.getLateFeeFixedAmount());
        clone.setFeeStructure(newStructure);
        return clone;
    }

    public void deleteStructure(Long id, User currentUser) {
        FeeStructure structure = getStructureById(id);
        structure.setStatus(FeeStructure.FeeStructureStatus.ARCHIVED);
        structure.setUpdatedAt(LocalDateTime.now());
        structureRepository.save(structure);
        auditService.logAction(currentUser.getId(), "DELETE", "FeeStructure", id, structure, null);
    }
}
