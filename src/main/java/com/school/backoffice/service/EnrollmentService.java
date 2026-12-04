package com.school.backoffice.service;

import com.school.backoffice.entity.Enrollment;
import com.school.backoffice.entity.SchoolClass;
import com.school.backoffice.entity.Student;
import com.school.backoffice.repository.EnrollmentRepository;
import com.school.backoffice.repository.SchoolClassRepository;
import com.school.backoffice.repository.StudentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Transactional
public class EnrollmentService {

    private final EnrollmentRepository enrollmentRepository;
    private final StudentRepository studentRepository;
    private final SchoolClassRepository classRepository;

    public Enrollment enrollStudent(Long studentId, Long classId, String academicYear) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new IllegalArgumentException("Student not found with id: " + studentId));
        
        SchoolClass schoolClass = classRepository.findById(classId)
                .orElseThrow(() -> new IllegalArgumentException("Class not found with id: " + classId));
        
        // Check if already enrolled
        Optional<Enrollment> existing = enrollmentRepository.findByStudentAndSchoolClassAndAcademicYear(student, schoolClass, academicYear);
        if (existing.isPresent()) {
            throw new IllegalArgumentException("Student already enrolled in this class for this academic year");
        }
        
        // Check class capacity
        long currentEnrollment = enrollmentRepository.countBySchoolClassIdAndStatus(classId, Enrollment.EnrollmentStatus.ENROLLED);
        if (currentEnrollment >= schoolClass.getMaxStudents()) {
            throw new IllegalArgumentException("Class is full. Maximum capacity: " + schoolClass.getMaxStudents());
        }
        
        Enrollment enrollment = Enrollment.builder()
                .student(student)
                .schoolClass(schoolClass)
                .academicYear(academicYear)
                .enrollmentDate(LocalDate.now())
                .status(Enrollment.EnrollmentStatus.ENROLLED)
                .build();
        
        return enrollmentRepository.save(enrollment);
    }

    public Optional<Enrollment> getEnrollmentById(Long id) {
        return enrollmentRepository.findById(id);
    }

    public List<Enrollment> getEnrollmentsByStudent(Long studentId) {
        return enrollmentRepository.findByStudentId(studentId);
    }

    public List<Enrollment> getEnrollmentsByClass(Long classId) {
        return enrollmentRepository.findBySchoolClassId(classId);
    }

    public List<Enrollment> getEnrollmentsByStudentAndStatus(Long studentId, Enrollment.EnrollmentStatus status) {
        return enrollmentRepository.findByStudentIdAndStatus(studentId, status);
    }

    public List<Enrollment> getEnrollmentsByClassAndStatus(Long classId, Enrollment.EnrollmentStatus status) {
        return enrollmentRepository.findBySchoolClassIdAndStatus(classId, status);
    }

    public Enrollment dropStudent(Long enrollmentId, String notes) {
        Enrollment enrollment = enrollmentRepository.findById(enrollmentId)
                .orElseThrow(() -> new IllegalArgumentException("Enrollment not found with id: " + enrollmentId));
        
        if (enrollment.getStatus() != Enrollment.EnrollmentStatus.ENROLLED) {
            throw new IllegalArgumentException("Can only drop currently enrolled students");
        }
        
        enrollment.setStatus(Enrollment.EnrollmentStatus.DROPPED);
        enrollment.setDropDate(LocalDate.now());
        enrollment.setNotes(notes);
        
        return enrollmentRepository.save(enrollment);
    }

    public Enrollment completeEnrollment(Long enrollmentId) {
        Enrollment enrollment = enrollmentRepository.findById(enrollmentId)
                .orElseThrow(() -> new IllegalArgumentException("Enrollment not found with id: " + enrollmentId));
        
        enrollment.setStatus(Enrollment.EnrollmentStatus.COMPLETED);
        return enrollmentRepository.save(enrollment);
    }

    public void deleteEnrollment(Long id) {
        if (!enrollmentRepository.existsById(id)) {
            throw new IllegalArgumentException("Enrollment not found with id: " + id);
        }
        enrollmentRepository.deleteById(id);
    }

    public long getEnrollmentCountByClass(Long classId) {
        return enrollmentRepository.countBySchoolClassIdAndStatus(classId, Enrollment.EnrollmentStatus.ENROLLED);
    }
}
