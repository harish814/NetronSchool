package com.school.backoffice.controller;

import com.school.backoffice.model.FeeStructure;
import com.school.backoffice.model.FeeComponent;
import com.school.backoffice.model.User;
import com.school.backoffice.security.CurrentUser;
import com.school.backoffice.service.FeeStructureService;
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
@RequestMapping("/api/fee-structures")
@RequiredArgsConstructor
@Validated
@CrossOrigin(origins = "*")
public class FeeStructureController {
    private final FeeStructureService structureService;

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    public ResponseEntity<FeeStructure> createStructure(@Valid @RequestBody FeeStructure structure, @CurrentUser User currentUser) {
        FeeStructure created = structureService.createStructure(structure, currentUser);
        return new ResponseEntity<>(created, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF', 'TEACHER')")
    public ResponseEntity<FeeStructure> getStructureById(@PathVariable Long id) {
        return ResponseEntity.ok(structureService.getStructureById(id));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF', 'TEACHER')")
    public ResponseEntity<Page<FeeStructure>> getAllStructures(
            @PageableDefault(size = 20, sort = "createdAt") Pageable pageable) {
        return ResponseEntity.ok(structureService.getAllStructures(pageable));
    }

    @GetMapping("/academic-year/{academicYear}")
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF', 'TEACHER')")
    public ResponseEntity<Page<FeeStructure>> getStructuresByAcademicYear(
            @PathVariable String academicYear,
            @RequestParam FeeStructure.FeeStructureStatus status,
            @PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(structureService.getStructuresByAcademicYear(academicYear, status, pageable));
    }

    @GetMapping("/applicable")
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF', 'TEACHER')")
    public ResponseEntity<List<FeeStructure>> getApplicableStructures(
            @RequestParam String academicYear,
            @RequestParam(required = false) Long classId,
            @RequestParam(required = false) Integer gradeLevel) {
        return ResponseEntity.ok(structureService.getApplicableStructures(academicYear, classId, gradeLevel));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    public ResponseEntity<FeeStructure> updateStructure(@PathVariable Long id, @Valid @RequestBody FeeStructure structureDetails, @CurrentUser User currentUser) {
        FeeStructure updated = structureService.updateStructure(id, structureDetails, currentUser);
        return ResponseEntity.ok(updated);
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    public ResponseEntity<FeeStructure> updateStructureStatus(@PathVariable Long id, @RequestParam FeeStructure.FeeStructureStatus status, @CurrentUser User currentUser) {
        FeeStructure updated = structureService.updateStructureStatus(id, status, currentUser);
        return ResponseEntity.ok(updated);
    }

    @PostMapping("/{structureId}/components")
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    public ResponseEntity<FeeComponent> addComponent(@PathVariable Long structureId, @Valid @RequestBody FeeComponent component, @CurrentUser User currentUser) {
        FeeComponent created = structureService.addComponent(structureId, component, currentUser);
        return new ResponseEntity<>(created, HttpStatus.CREATED);
    }

    @DeleteMapping("/{structureId}/components/{componentId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    public ResponseEntity<Void> removeComponent(@PathVariable Long structureId, @PathVariable Long componentId, @CurrentUser User currentUser) {
        structureService.removeComponent(structureId, componentId, currentUser);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{structureId}/components/reorder")
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    public ResponseEntity<Void> reorderComponents(@PathVariable Long structureId, @RequestBody List<Long> componentIdsInOrder, @CurrentUser User currentUser) {
        structureService.reorderComponents(structureId, componentIdsInOrder, currentUser);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{structureId}/clone")
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    public ResponseEntity<FeeStructure> cloneStructure(@PathVariable Long structureId, @RequestParam String newAcademicYear, @CurrentUser User currentUser) {
        FeeStructure cloned = structureService.cloneStructure(structureId, newAcademicYear, currentUser);
        return new ResponseEntity<>(cloned, HttpStatus.CREATED);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteStructure(@PathVariable Long id, @CurrentUser User currentUser) {
        structureService.deleteStructure(id, currentUser);
        return ResponseEntity.noContent().build();
    }
}
