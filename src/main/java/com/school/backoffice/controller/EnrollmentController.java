package com.school.backoffice.controller;

import com.school.backoffice.entity.Enrollment;
import com.school.backoffice.service.EnrollmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/enrollments")
@RequiredArgsConstructor
public class EnrollmentController {

    private final EnrollmentService enrollmentService;

    @PostMapping
    public ResponseEntity<Enrollment> enrollStudent(
            @RequestParam Long studentId,
            @RequestParam Long classId,
            @RequestParam String academicYear) {
        Enrollment enrollment = enrollmentService.enrollStudent(studentId, classId, academicYear);
        return ResponseEntity.status(HttpStatus.CREATED).body(enrollment);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Enrollment> getEnrollment(@PathVariable Long id) {
        return enrollmentService.getEnrollmentById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/student/{studentId}")
    public ResponseEntity<List<Enrollment>> getEnrollmentsByStudent(@PathVariable Long studentId) {
        return ResponseEntity.ok(enrollmentService.getEnrollmentsByStudent(studentId));
    }

    @GetMapping("/class/{classId}")
    public ResponseEntity<List<Enrollment>> getEnrollmentsByClass(@PathVariable Long classId) {
        return ResponseEntity.ok(enrollmentService.getEnrollmentsByClass(classId));
    }

    @GetMapping("/student/{studentId}/status/{status}")
    public ResponseEntity<List<Enrollment>> getEnrollmentsByStudentAndStatus(
            @PathVariable Long studentId,
            @PathVariable Enrollment.EnrollmentStatus status) {
        return ResponseEntity.ok(enrollmentService.getEnrollmentsByStudentAndStatus(studentId, status));
    }

    @GetMapping("/class/{classId}/status/{status}")
    public ResponseEntity<List<Enrollment>> getEnrollmentsByClassAndStatus(
            @PathVariable Long classId,
            @PathVariable Enrollment.EnrollmentStatus status) {
        return ResponseEntity.ok(enrollmentService.getEnrollmentsByClassAndStatus(classId, status));
    }

    @PutMapping("/{id}/drop")
    public ResponseEntity<Enrollment> dropStudent(
            @PathVariable Long id,
            @RequestParam(required = false) String notes) {
        Enrollment enrollment = enrollmentService.dropStudent(id, notes);
        return ResponseEntity.ok(enrollment);
    }

    @PutMapping("/{id}/complete")
    public ResponseEntity<Enrollment> completeEnrollment(@PathVariable Long id) {
        Enrollment enrollment = enrollmentService.completeEnrollment(id);
        return ResponseEntity.ok(enrollment);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteEnrollment(@PathVariable Long id) {
        enrollmentService.deleteEnrollment(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/class/{classId}/count")
    public ResponseEntity<Long> getEnrollmentCountByClass(@PathVariable Long classId) {
        return ResponseEntity.ok(enrollmentService.getEnrollmentCountByClass(classId));
    }
}
