package com.school.backoffice.controller;

import com.school.backoffice.entity.SchoolClass;
import com.school.backoffice.service.SchoolClassService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/classes")
@RequiredArgsConstructor
public class ClassController {

    private final SchoolClassService classService;

    @PostMapping
    public ResponseEntity<SchoolClass> createClass(@RequestBody SchoolClass schoolClass) {
        SchoolClass created = classService.createClass(schoolClass);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @GetMapping("/{id}")
    public ResponseEntity<SchoolClass> getClass(@PathVariable Long id) {
        return classService.getClassById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping
    public ResponseEntity<Page<SchoolClass>> getAllClasses(@PageableDefault(size = 20) Pageable pageable) {
        return ResponseEntity.ok(classService.getAllClasses(pageable));
    }

    @GetMapping("/list")
    public ResponseEntity<List<SchoolClass>> getAllClassesList() {
        return ResponseEntity.ok(classService.getAllClasses());
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<List<SchoolClass>> getClassesByStatus(@PathVariable SchoolClass.ClassStatus status) {
        return ResponseEntity.ok(classService.getClassesByStatus(status));
    }

    @GetMapping("/academic-year/{academicYear}")
    public ResponseEntity<List<SchoolClass>> getClassesByAcademicYear(@PathVariable String academicYear) {
        return ResponseEntity.ok(classService.getClassesByAcademicYear(academicYear));
    }

    @GetMapping("/teacher/{teacherId}")
    public ResponseEntity<List<SchoolClass>> getClassesByTeacher(@PathVariable Long teacherId) {
        return ResponseEntity.ok(classService.getClassesByTeacherId(teacherId));
    }

    @GetMapping("/search")
    public ResponseEntity<List<SchoolClass>> searchClasses(@RequestParam String q) {
        return ResponseEntity.ok(classService.searchClasses(q));
    }

    @PutMapping("/{id}")
    public ResponseEntity<SchoolClass> updateClass(@PathVariable Long id, @RequestBody SchoolClass classDetails) {
        SchoolClass updated = classService.updateClass(id, classDetails);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteClass(@PathVariable Long id) {
        classService.deleteClass(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/count")
    public ResponseEntity<Long> getClassCount() {
        return ResponseEntity.ok(classService.getClassCount());
    }
}
