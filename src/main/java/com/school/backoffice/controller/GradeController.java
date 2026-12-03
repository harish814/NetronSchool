package com.school.backoffice.controller;

import com.school.backoffice.model.Grade;
import com.school.backoffice.service.GradeService;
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
@RequestMapping("/api/grades")
@Validated
@CrossOrigin(origins = "*")
public class GradeController {
    private final GradeService gradeService;

    @Autowired
    public GradeController(GradeService gradeService) {
        this.gradeService = gradeService;
    }

    @PostMapping
    public ResponseEntity<Grade> createGrade(
            @RequestParam Long studentId,
            @RequestParam Long classId,
            @Valid @RequestBody Grade grade) {
        Grade created = gradeService.createGrade(studentId, classId, grade);
        return new ResponseEntity<>(created, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Grade> getGradeById(@PathVariable Long id) {
        return gradeService.getGradeById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping
    public ResponseEntity<Page<Grade>> getAllGrades(
            @PageableDefault(size = 20) Pageable pageable) {
        Page<Grade> grades = gradeService.getAllGrades(pageable);
        return ResponseEntity.ok(grades);
    }

    @GetMapping("/student/{studentId}")
    public ResponseEntity<List<Grade>> getGradesByStudent(@PathVariable Long studentId) {
        List<Grade> grades = gradeService.getGradesByStudent(studentId);
        return ResponseEntity.ok(grades);
    }

    @GetMapping("/class/{classId}")
    public ResponseEntity<List<Grade>> getGradesByClass(@PathVariable Long classId) {
        List<Grade> grades = gradeService.getGradesByClass(classId);
        return ResponseEntity.ok(grades);
    }

    @GetMapping("/student/{studentId}/class/{classId}")
    public ResponseEntity<List<Grade>> getGradesByStudentAndClass(@PathVariable Long studentId, @PathVariable Long classId) {
        List<Grade> grades = gradeService.getGradesByStudentAndClass(studentId, classId);
        return ResponseEntity.ok(grades);
    }

    @GetMapping("/student/{studentId}/class/{classId}/ordered")
    public ResponseEntity<List<Grade>> getGradesByStudentAndClassOrdered(@PathVariable Long studentId, @PathVariable Long classId) {
        List<Grade> grades = gradeService.getGradesByStudentAndClassOrdered(studentId, classId);
        return ResponseEntity.ok(grades);
    }

    @GetMapping("/type/{type}")
    public ResponseEntity<List<Grade>> getGradesByType(@PathVariable Grade.GradeType type) {
        List<Grade> grades = gradeService.getGradesByType(type);
        return ResponseEntity.ok(grades);
    }

    @GetMapping("/class/{classId}/type/{type}")
    public ResponseEntity<List<Grade>> getGradesByClassAndType(@PathVariable Long classId, @PathVariable Grade.GradeType type) {
        List<Grade> grades = gradeService.getGradesByClassAndType(classId, type);
        return ResponseEntity.ok(grades);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Grade> updateGrade(@PathVariable Long id, @Valid @RequestBody Grade gradeDetails) {
        Grade updated = gradeService.updateGrade(id, gradeDetails);
        return ResponseEntity.ok(updated);
    }

    @GetMapping("/student/{studentId}/class/{classId}/average")
    public ResponseEntity<Double> getStudentClassAverage(@PathVariable Long studentId, @PathVariable Long classId) {
        Double average = gradeService.getStudentClassAverage(studentId, classId);
        return ResponseEntity.ok(average != null ? average : 0.0);
    }

    @GetMapping("/class/{classId}/type/{type}/average")
    public ResponseEntity<Double> getClassAverageByType(@PathVariable Long classId, @PathVariable Grade.GradeType type) {
        Double average = gradeService.getClassAverageByType(classId, type);
        return ResponseEntity.ok(average != null ? average : 0.0);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteGrade(@PathVariable Long id) {
        gradeService.deleteGrade(id);
        return ResponseEntity.noContent().build();
    }
}
