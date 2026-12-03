package com.school.backoffice.service;

import com.school.backoffice.model.Teacher;
import com.school.backoffice.repository.TeacherRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.util.List;
import java.util.Optional;

@Service
@Validated
@Transactional
public class TeacherService {
    private final TeacherRepository teacherRepository;

    @Autowired
    public TeacherService(TeacherRepository teacherRepository) {
        this.teacherRepository = teacherRepository;
    }

    public Teacher createTeacher(@Valid Teacher teacher) {
        if (teacherRepository.existsByEmail(teacher.getEmail())) {
            throw new IllegalArgumentException("Email already exists: " + teacher.getEmail());
        }
        return teacherRepository.save(teacher);
    }

    public Optional<Teacher> getTeacherById(Long id) {
        return teacherRepository.findById(id);
    }

    public Page<Teacher> getAllTeachers(Pageable pageable) {
        return teacherRepository.findAll(pageable);
    }

    public List<Teacher> getTeachersByStatus(Teacher.TeacherStatus status) {
        return teacherRepository.findByStatus(status);
    }

    public List<Teacher> searchTeachersByName(String name) {
        return teacherRepository.searchByName(name);
    }

    public List<Teacher> getTeachersBySubject(String subject) {
        return teacherRepository.findBySubject(subject);
    }

    public Teacher updateTeacher(Long id, @Valid Teacher teacherDetails) {
        Teacher teacher = teacherRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Teacher not found with id: " + id));
        
        if (!teacher.getEmail().equals(teacherDetails.getEmail()) && 
            teacherRepository.existsByEmail(teacherDetails.getEmail())) {
            throw new IllegalArgumentException("Email already exists: " + teacherDetails.getEmail());
        }
        
        teacher.setFirstName(teacherDetails.getFirstName());
        teacher.setLastName(teacherDetails.getLastName());
        teacher.setEmail(teacherDetails.getEmail());
        teacher.setDateOfBirth(teacherDetails.getDateOfBirth());
        teacher.setPhoneNumber(teacherDetails.getPhoneNumber());
        teacher.setAddress(teacherDetails.getAddress());
        teacher.setStatus(teacherDetails.getStatus());
        teacher.setSubjects(teacherDetails.getSubjects());
        
        return teacherRepository.save(teacher);
    }

    public void deleteTeacher(Long id) {
        if (!teacherRepository.existsById(id)) {
            throw new EntityNotFoundException("Teacher not found with id: " + id);
        }
        teacherRepository.deleteById(id);
    }

    public Teacher updateTeacherStatus(Long id, Teacher.TeacherStatus status) {
        Teacher teacher = teacherRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Teacher not found with id: " + id));
        teacher.setStatus(status);
        return teacherRepository.save(teacher);
    }

    public Teacher addSubject(Long id, String subject) {
        Teacher teacher = teacherRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Teacher not found with id: " + id));
        teacher.getSubjects().add(subject);
        return teacherRepository.save(teacher);
    }

    public Teacher removeSubject(Long id, String subject) {
        Teacher teacher = teacherRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Teacher not found with id: " + id));
        teacher.getSubjects().remove(subject);
        return teacherRepository.save(teacher);
    }
}
