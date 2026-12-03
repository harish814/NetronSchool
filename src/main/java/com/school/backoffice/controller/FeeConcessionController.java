package com.school.backoffice.controller;

import com.school.backoffice.model.FeeConcession;
import com.school.backoffice.model.User;
import com.school.backoffice.security.CurrentUser;
import com.school.backoffice.service.FeeConcessionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/fee-concessions")
@RequiredArgsConstructor
@Validated
@CrossOrigin(origins = "*")
public class FeeConcessionController {
    private final FeeConcessionService concessionService;

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    public ResponseEntity<FeeConcession> createConcession(@Valid @RequestBody FeeConcession concession, @CurrentUser User currentUser) {
        FeeConcession created = concessionService.createConcession(concession, currentUser);
        return new ResponseEntity<>(created, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF', 'TEACHER')")
    public ResponseEntity<FeeConcession> getConcessionById(@PathVariable Long id) {
        return ResponseEntity.ok(concessionService.getConcessionById(id));
    }

    @GetMapping("/student/{studentId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF', 'TEACHER') or @studentSecurity.isOwner(#studentId, authentication)")
    public ResponseEntity<List<FeeConcession>> getConcessionsByStudent(@PathVariable Long studentId) {
        return ResponseEntity.ok(concessionService.getConcessionsByStudent(studentId));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    public ResponseEntity<FeeConcession> updateConcession(@PathVariable Long id, @Valid @RequestBody FeeConcession concessionDetails, @CurrentUser User currentUser) {
        FeeConcession updated = concessionService.updateConcession(id, concessionDetails, currentUser);
        return ResponseEntity.ok(updated);
    }

    @PatchMapping("/{id}/revoke")
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    public ResponseEntity<Void> revokeConcession(@PathVariable Long id, @CurrentUser User currentUser) {
        concessionService.revokeConcession(id, currentUser);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/expire-old")
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    public ResponseEntity<Void> expireOldConcessions() {
        concessionService.expireOldConcessions();
        return ResponseEntity.ok().build();
    }
}
