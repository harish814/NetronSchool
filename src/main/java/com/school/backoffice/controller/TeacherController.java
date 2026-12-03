package com.school.backoffice.controller;

import com.school.backoffice.model.Teacher;
import com.school.backoffice.service.TeacherService;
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
@RequestMapping("/api/teachers")
@Validated
@CrossOrigin(origins = "*")
public class TeacherController {
    private final TeacherService teacherService;

    @Autowired
    public TeacherController(TeacherService teacherService) {
        this.teacherService = teacherService;
    }

    @PostMapping
    public ResponseEntity<Teacher> createTeacher(@Valid @RequestBody Teacher teacher) {
        Teacher created = teacherService.createTeacher(teacher);
        return new ResponseEntity<>(created, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Teacher> getTeacherById(@PathVariable Long id) {
        return teacherService.getTeacherById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping
    public ResponseEntity<Page<Teacher>> getAllTeachers(
            @PageableDefault(size = 20, sort = "lastName") Pageable pageable) {
        Page<Teacher> teachers = teacherService.getAllTeachers(pageable);
        return ResponseEntity.ok(teachers);
    }

    @GetMapping("/search")
    public ResponseEntity<List<Teacher>> searchTeachers(@RequestParam String name) {
        List<Teacher> teachers = teacherService.searchTeachersByName(name);
        return ResponseEntity.ok(teachers);
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<List<Teacher>> getTeachersByStatus(@PathVariable Teacher.TeacherStatus status) {
        List<Teacher> teachers = teacherService.getTeachersByStatus(status);
        return ResponseEntity.ok(teachers);
    }

    @GetMapping("/subject/{subject}")
    public ResponseEntity<List<Teacher>> getTeachersBySubject(@PathVariable String subject) {
        List<Teacher> teachers = teacherService.getTeachersBySubject(subject);
        return ResponseEntity.ok(teachers);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Teacher> updateTeacher(@PathVariable Long id, @Valid @RequestBody Teacher teacherDetails) {
        Teacher updated = teacherService.updateTeacher(id, teacherDetails);
        return ResponseEntity.ok(updated);
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<Teacher> updateTeacherStatus(@PathVariable Long id, @RequestParam Teacher.TeacherStatus status) {
        Teacher updated = teacherService.updateTeacherStatus(id, status);
        return ResponseEntity.ok(updated);
    }

    @PostMapping("/{id}/subjects")
    public ResponseEntity<Teacher> addSubject(@PathVariable Long id, @RequestParam String subject) {
        Teacher updated = teacherService.addSubject(id, subject);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}/subjects")
    public ResponseEntity<Teacher> removeSubject(@PathVariable Long id, @RequestParam String subject) {
        Teacher updated = teacherService.removeSubject(id, subject);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTeacher(@PathVariable Long id) {
        teacherService.deleteTeacher(id);
        return ResponseEntity.noContent().build();
    }
}
