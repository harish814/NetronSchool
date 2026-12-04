package com.school.backoffice.service;

import com.school.backoffice.entity.Teacher;
import com.school.backoffice.repository.TeacherRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class TeacherService {

    private final TeacherRepository teacherRepository;

    public Teacher createTeacher(Teacher teacher) {
        if (teacherRepository.existsByEmail(teacher.getEmail())) {
            throw new IllegalArgumentException("Email already exists: " + teacher.getEmail());
        }
        if (teacher.getEmployeeId() != null && teacherRepository.existsByEmployeeId(teacher.getEmployeeId())) {
            throw new IllegalArgumentException("Employee ID already exists: " + teacher.getEmployeeId());
        }
        return teacherRepository.save(teacher);
    }

    public Optional<Teacher> getTeacherById(Long id) {
        return teacherRepository.findById(id);
    }

    public Page<Teacher> getAllTeachers(Pageable pageable) {
        return teacherRepository.findAll(pageable);
    }

    public List<Teacher> getAllTeachers() {
        return teacherRepository.findAll();
    }

    public List<Teacher> getTeachersByStatus(Teacher.TeacherStatus status) {
        return teacherRepository.findByStatus(status);
    }

    public List<Teacher> searchTeachers(String query) {
        return teacherRepository.searchByNameOrEmail(query);
    }

    public List<Teacher> getTeachersBySubject(String subject) {
        return teacherRepository.findBySubjectsContaining(subject);
    }

    public Teacher updateTeacher(Long id, Teacher teacherDetails) {
        Teacher teacher = teacherRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Teacher not found with id: " + id));
        
        if (!teacher.getEmail().equals(teacherDetails.getEmail()) && 
            teacherRepository.existsByEmail(teacherDetails.getEmail())) {
            throw new IllegalArgumentException("Email already exists: " + teacherDetails.getEmail());
        }
        
        teacher.setFirstName(teacherDetails.getFirstName());
        teacher.setLastName(teacherDetails.getLastName());
        teacher.setEmail(teacherDetails.getEmail());
        teacher.setPhone(teacherDetails.getPhone());
        teacher.setDateOfBirth(teacherDetails.getDateOfBirth());
        teacher.setAddress(teacherDetails.getAddress());
        teacher.setHireDate(teacherDetails.getHireDate());
        teacher.setEmployeeId(teacherDetails.getEmployeeId());
        teacher.setStatus(teacherDetails.getStatus());
        teacher.setSubjects(teacherDetails.getSubjects());
        
        return teacherRepository.save(teacher);
    }

    public void deleteTeacher(Long id) {
        if (!teacherRepository.existsById(id)) {
            throw new IllegalArgumentException("Teacher not found with id: " + id);
        }
        teacherRepository.deleteById(id);
    }

    public long getTeacherCount() {
        return teacherRepository.count();
    }
}
