package com.school.backoffice.service;

import com.school.backoffice.model.Class;
import com.school.backoffice.model.Enrollment;
import com.school.backoffice.model.Student;
import com.school.backoffice.repository.ClassRepository;
import com.school.backoffice.repository.EnrollmentRepository;
import com.school.backoffice.repository.StudentRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
@Validated
@Transactional
public class EnrollmentService {
    private final EnrollmentRepository enrollmentRepository;
    private final StudentRepository studentRepository;
    private final ClassRepository classRepository;

    @Autowired
    public EnrollmentService(EnrollmentRepository enrollmentRepository,
                           StudentRepository studentRepository,
                           ClassRepository classRepository) {
        this.enrollmentRepository = enrollmentRepository;
        this.studentRepository = studentRepository;
        this.classRepository = classRepository;
    }

    public Enrollment enrollStudent(Long studentId, Long classId) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new EntityNotFoundException("Student not found with id: " + studentId));
        Class clazz = classRepository.findById(classId)
                .orElseThrow(() -> new EntityNotFoundException("Class not found with id: " + classId));

        if (enrollmentRepository.existsByStudentAndClazz(student, clazz)) {
            throw new IllegalStateException("Student already enrolled in this class");
        }

        long enrolledCount = enrollmentRepository.countByClazzAndStatus(clazz, Enrollment.EnrollmentStatus.ENROLLED);
        if (enrolledCount >= clazz.getMaxStudents()) {
            throw new IllegalStateException("Class is full. Max students: " + clazz.getMaxStudents());
        }

        Enrollment enrollment = new Enrollment();
        enrollment.setStudent(student);
        enrollment.setClazz(clazz);
        enrollment.setEnrollmentDate(LocalDate.now());
        enrollment.setStatus(Enrollment.EnrollmentStatus.ENROLLED);

        return enrollmentRepository.save(enrollment);
    }

    public Optional<Enrollment> getEnrollmentById(Long id) {
        return enrollmentRepository.findById(id);
    }

    public List<Enrollment> getEnrollmentsByStudent(Long studentId) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new EntityNotFoundException("Student not found with id: " + studentId));
        return enrollmentRepository.findByStudent(student);
    }

    public List<Enrollment> getEnrollmentsByClass(Long classId) {
        Class clazz = classRepository.findById(classId)
                .orElseThrow(() -> new EntityNotFoundException("Class not found with id: " + classId));
        return enrollmentRepository.findByClazz(clazz);
    }

    public List<Enrollment> getEnrollmentsByStatus(Enrollment.EnrollmentStatus status) {
        return enrollmentRepository.findByStatus(status);
    }

    public Page<Enrollment> getAllEnrollments(Pageable pageable) {
        return enrollmentRepository.findAll(pageable);
    }

    public Enrollment dropStudent(Long enrollmentId, String reason) {
        Enrollment enrollment = enrollmentRepository.findById(enrollmentId)
                .orElseThrow(() -> new EntityNotFoundException("Enrollment not found with id: " + enrollmentId));
        
        enrollment.setStatus(Enrollment.EnrollmentStatus.DROPPED);
        enrollment.setDropDate(LocalDate.now());
        enrollment.setDropReason(reason);
        
        return enrollmentRepository.save(enrollment);
    }

    public Enrollment completeEnrollment(Long enrollmentId) {
        Enrollment enrollment = enrollmentRepository.findById(enrollmentId)
                .orElseThrow(() -> new EntityNotFoundException("Enrollment not found with id: " + enrollmentId));
        
        enrollment.setStatus(Enrollment.EnrollmentStatus.COMPLETED);
        return enrollmentRepository.save(enrollment);
    }

    public void deleteEnrollment(Long id) {
        if (!enrollmentRepository.existsById(id)) {
            throw new EntityNotFoundException("Enrollment not found with id: " + id);
        }
        enrollmentRepository.deleteById(id);
    }

    public Enrollment waitlistStudent(Long studentId, Long classId) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new EntityNotFoundException("Student not found with id: " + studentId));
        Class clazz = classRepository.findById(classId)
                .orElseThrow(() -> new EntityNotFoundException("Class not found with id: " + classId));

        if (enrollmentRepository.existsByStudentAndClazz(student, clazz)) {
            throw new IllegalStateException("Student already has enrollment record for this class");
        }

        Enrollment enrollment = new Enrollment();
        enrollment.setStudent(student);
        enrollment.setClazz(clazz);
        enrollment.setEnrollmentDate(LocalDate.now());
        enrollment.setStatus(Enrollment.EnrollmentStatus.WAITLISTED);

        return enrollmentRepository.save(enrollment);
    }
}
