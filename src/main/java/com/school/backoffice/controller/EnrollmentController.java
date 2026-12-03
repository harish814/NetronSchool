package com.school.backoffice.controller;

import com.school.backoffice.model.Enrollment;
import com.school.backoffice.service.EnrollmentService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/enrollments")
@Validated
@CrossOrigin(origins = "*")
public class EnrollmentController {
    private final EnrollmentService enrollmentService;

    @Autowired
    public EnrollmentController(EnrollmentService enrollmentService) {
        this.enrollmentService = enrollmentService;
    }

    @PostMapping
    public ResponseEntity<Enrollment> enrollStudent(@RequestParam Long studentId, @RequestParam Long classId) {
        Enrollment enrollment = enrollmentService.enrollStudent(studentId, classId);
        return new ResponseEntity<>(enrollment, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Enrollment> getEnrollmentById(@PathVariable Long id) {
        return enrollmentService.getEnrollmentById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping
    public ResponseEntity<Page<Enrollment>> getAllEnrollments(
            @PageableDefault(size = 20) Pageable pageable) {
        Page<Enrollment> enrollments = enrollmentService.getAllEnrollments(pageable);
        return ResponseEntity.ok(enrollments);
    }

    @GetMapping("/student/{studentId}")
    public ResponseEntity<List<Enrollment>> getEnrollmentsByStudent(@PathVariable Long studentId) {
        List<Enrollment> enrollments = enrollmentService.getEnrollmentsByStudent(studentId);
        return ResponseEntity.ok(enrollments);
    }

    @GetMapping("/class/{classId}")
    public ResponseEntity<List<Enrollment>> getEnrollmentsByClass(@PathVariable Long classId) {
        List<Enrollment> enrollments = enrollmentService.getEnrollmentsByClass(classId);
        return ResponseEntity.ok(enrollments);
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<List<Enrollment>> getEnrollmentsByStatus(@PathVariable Enrollment.EnrollmentStatus status) {
        List<Enrollment> enrollments = enrollmentService.getEnrollmentsByStatus(status);
        return ResponseEntity.ok(enrollments);
    }

    @PatchMapping("/{id}/drop")
    public ResponseEntity<Enrollment> dropStudent(@PathVariable Long id, @RequestParam String reason) {
        Enrollment enrollment = enrollmentService.dropStudent(id, reason);
        return ResponseEntity.ok(enrollment);
    }

    @PatchMapping("/{id}/complete")
    public ResponseEntity<Enrollment> completeEnrollment(@PathVariable Long id) {
        Enrollment enrollment = enrollmentService.completeEnrollment(id);
        return ResponseEntity.ok(enrollment);
    }

    @PostMapping("/waitlist")
    public ResponseEntity<Enrollment> waitlistStudent(@RequestParam Long studentId, @RequestParam Long classId) {
        Enrollment enrollment = enrollmentService.waitlistStudent(studentId, classId);
        return new ResponseEntity<>(enrollment, HttpStatus.CREATED);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteEnrollment(@PathVariable Long id) {
        enrollmentService.deleteEnrollment(id);
        return ResponseEntity.noContent().build();
    }
}
