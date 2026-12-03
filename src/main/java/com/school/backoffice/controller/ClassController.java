package com.school.backoffice.controller;

import com.school.backoffice.model.Class;
import com.school.backoffice.service.ClassService;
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
@RequestMapping("/api/classes")
@Validated
@CrossOrigin(origins = "*")
public class ClassController {
    private final ClassService classService;

    @Autowired
    public ClassController(ClassService classService) {
        this.classService = classService;
    }

    @PostMapping
    public ResponseEntity<Class> createClass(@Valid @RequestBody Class clazz) {
        Class created = classService.createClass(clazz);
        return new ResponseEntity<>(created, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Class> getClassById(@PathVariable Long id) {
        return classService.getClassById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping
    public ResponseEntity<Page<Class>> getAllClasses(
            @PageableDefault(size = 20, sort = "className") Pageable pageable) {
        Page<Class> classes = classService.getAllClasses(pageable);
        return ResponseEntity.ok(classes);
    }

    @GetMapping("/search")
    public ResponseEntity<List<Class>> searchClasses(@RequestParam String name) {
        List<Class> classes = classService.searchClassesByName(name);
        return ResponseEntity.ok(classes);
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<List<Class>> getClassesByStatus(@PathVariable Class.ClassStatus status) {
        List<Class> classes = classService.getClassesByStatus(status);
        return ResponseEntity.ok(classes);
    }

    @GetMapping("/grade/{gradeLevel}")
    public ResponseEntity<List<Class>> getClassesByGradeLevel(@PathVariable Integer gradeLevel) {
        List<Class> classes = classService.getClassesByGradeLevel(gradeLevel);
        return ResponseEntity.ok(classes);
    }

    @GetMapping("/academic-year/{academicYear}")
    public ResponseEntity<List<Class>> getClassesByAcademicYear(@PathVariable String academicYear) {
        List<Class> classes = classService.getClassesByAcademicYear(academicYear);
        return ResponseEntity.ok(classes);
    }

    @GetMapping("/student/{studentId}")
    public ResponseEntity<List<Class>> getClassesByStudentId(@PathVariable Long studentId) {
        List<Class> classes = classService.getClassesByStudentId(studentId);
        return ResponseEntity.ok(classes);
    }

    @GetMapping("/teacher/{teacherId}")
    public ResponseEntity<List<Class>> getClassesByTeacherId(@PathVariable Long teacherId) {
        List<Class> classes = classService.getClassesByTeacherId(teacherId);
        return ResponseEntity.ok(classes);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Class> updateClass(@PathVariable Long id, @Valid @RequestBody Class classDetails) {
        Class updated = classService.updateClass(id, classDetails);
        return ResponseEntity.ok(updated);
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<Class> updateClassStatus(@PathVariable Long id, @RequestParam Class.ClassStatus status) {
        Class updated = classService.updateClassStatus(id, status);
        return ResponseEntity.ok(updated);
    }

    @PostMapping("/{classId}/students/{studentId}")
    public ResponseEntity<Class> addStudentToClass(@PathVariable Long classId, @PathVariable Long studentId) {
        Class updated = classService.addStudentToClass(classId, studentId);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{classId}/students/{studentId}")
    public ResponseEntity<Class> removeStudentFromClass(@PathVariable Long classId, @PathVariable Long studentId) {
        Class updated = classService.removeStudentFromClass(classId, studentId);
        return ResponseEntity.ok(updated);
    }

    @PostMapping("/{classId}/teachers/{teacherId}")
    public ResponseEntity<Class> addTeacherToClass(@PathVariable Long classId, @PathVariable Long teacherId) {
        Class updated = classService.addTeacherToClass(classId, teacherId);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{classId}/teachers/{teacherId}")
    public ResponseEntity<Class> removeTeacherFromClass(@PathVariable Long classId, @PathVariable Long teacherId) {
        Class updated = classService.removeTeacherFromClass(classId, teacherId);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteClass(@PathVariable Long id) {
        classService.deleteClass(id);
        return ResponseEntity.noContent().build();
    }
}
