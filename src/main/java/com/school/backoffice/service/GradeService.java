package com.school.backoffice.service;

import com.school.backoffice.model.Class;
import com.school.backoffice.model.Grade;
import com.school.backoffice.model.Student;
import com.school.backoffice.repository.ClassRepository;
import com.school.backoffice.repository.GradeRepository;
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
public class GradeService {
    private final GradeRepository gradeRepository;
    private final StudentRepository studentRepository;
    private final ClassRepository classRepository;

    @Autowired
    public GradeService(GradeRepository gradeRepository,
                       StudentRepository studentRepository,
                       ClassRepository classRepository) {
        this.gradeRepository = gradeRepository;
        this.studentRepository = studentRepository;
        this.classRepository = classRepository;
    }

    public Grade createGrade(Long studentId, Long classId, @Valid Grade grade) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new EntityNotFoundException("Student not found with id: " + studentId));
        Class clazz = classRepository.findById(classId)
                .orElseThrow(() -> new EntityNotFoundException("Class not found with id: " + classId));

        grade.setStudent(student);
        grade.setClazz(clazz);
        grade.setGradedDate(LocalDate.now());
        grade.setLetterGrade(calculateLetterGrade(grade.getPercentage().doubleValue()));
        
        return gradeRepository.save(grade);
    }

    public Optional<Grade> getGradeById(Long id) {
        return gradeRepository.findById(id);
    }

    public List<Grade> getGradesByStudent(Long studentId) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new EntityNotFoundException("Student not found with id: " + studentId));
        return gradeRepository.findByStudent(student);
    }

    public List<Grade> getGradesByClass(Long classId) {
        Class clazz = classRepository.findById(classId)
                .orElseThrow(() -> new EntityNotFoundException("Class not found with id: " + classId));
        return gradeRepository.findByClass(clazz);
    }

    public List<Grade> getGradesByStudentAndClass(Long studentId, Long classId) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new EntityNotFoundException("Student not found with id: " + studentId));
        Class clazz = classRepository.findById(classId)
                .orElseThrow(() -> new EntityNotFoundException("Class not found with id: " + classId));
        return gradeRepository.findByStudentAndClass(student, clazz);
    }

    public List<Grade> getGradesByType(Grade.GradeType type) {
        return gradeRepository.findByType(type);
    }

    public List<Grade> getGradesByClassAndType(Long classId, Grade.GradeType type) {
        Class clazz = classRepository.findById(classId)
                .orElseThrow(() -> new EntityNotFoundException("Class not found with id: " + classId));
        return gradeRepository.findByClassAndType(clazz, type);
    }

    public List<Grade> getGradesByStudentAndClassOrdered(Long studentId, Long classId) {
        return gradeRepository.findByStudentIdAndClassIdOrderByGradedDateDesc(studentId, classId);
    }

    public Page<Grade> getAllGrades(Pageable pageable) {
        return gradeRepository.findAll(pageable);
    }

    public Grade updateGrade(Long id, @Valid Grade gradeDetails) {
        Grade grade = gradeRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Grade not found with id: " + id));
        
        grade.setAssignmentName(gradeDetails.getAssignmentName());
        grade.setDescription(gradeDetails.getDescription());
        grade.setScore(gradeDetails.getScore());
        grade.setMaxScore(gradeDetails.getMaxScore());
        grade.setType(gradeDetails.getType());
        grade.setLetterGrade(calculateLetterGrade(grade.getPercentage().doubleValue()));
        
        return gradeRepository.save(grade);
    }

    public void deleteGrade(Long id) {
        if (!gradeRepository.existsById(id)) {
            throw new EntityNotFoundException("Grade not found with id: " + id);
        }
        gradeRepository.deleteById(id);
    }

    public Double getStudentClassAverage(Long studentId, Long classId) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new EntityNotFoundException("Student not found with id: " + studentId));
        Class clazz = classRepository.findById(classId)
                .orElseThrow(() -> new EntityNotFoundException("Class not found with id: " + classId));
        return gradeRepository.getAveragePercentageByStudentAndClass(student, clazz);
    }

    public Double getClassAverageByType(Long classId, Grade.GradeType type) {
        Class clazz = classRepository.findById(classId)
                .orElseThrow(() -> new EntityNotFoundException("Class not found with id: " + classId));
        return gradeRepository.getClassAverageByType(clazz, type);
    }

    private String calculateLetterGrade(Double percentage) {
        if (percentage == null) return "N/A";
        if (percentage >= 97) return "A+";
        if (percentage >= 93) return "A";
        if (percentage >= 90) return "A-";
        if (percentage >= 87) return "B+";
        if (percentage >= 83) return "B";
        if (percentage >= 80) return "B-";
        if (percentage >= 77) return "C+";
        if (percentage >= 73) return "C";
        if (percentage >= 70) return "C-";
        if (percentage >= 67) return "D+";
        if (percentage >= 63) return "D";
        if (percentage >= 60) return "D-";
        return "F";
    }
}
