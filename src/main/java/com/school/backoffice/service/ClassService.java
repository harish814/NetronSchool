package com.school.backoffice.service;

import com.school.backoffice.model.Class;
import com.school.backoffice.model.Student;
import com.school.backoffice.model.Teacher;
import com.school.backoffice.repository.ClassRepository;
import com.school.backoffice.repository.StudentRepository;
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
public class ClassService {
    private final ClassRepository classRepository;
    private final StudentRepository studentRepository;
    private final TeacherRepository teacherRepository;

    @Autowired
    public ClassService(ClassRepository classRepository, 
                       StudentRepository studentRepository,
                       TeacherRepository teacherRepository) {
        this.classRepository = classRepository;
        this.studentRepository = studentRepository;
        this.teacherRepository = teacherRepository;
    }

    public Class createClass(@Valid Class clazz) {
        return classRepository.save(clazz);
    }

    public Optional<Class> getClassById(Long id) {
        return classRepository.findById(id);
    }

    public Page<Class> getAllClasses(Pageable pageable) {
        return classRepository.findAll(pageable);
    }

    public List<Class> getClassesByStatus(Class.ClassStatus status) {
        return classRepository.findByStatus(status);
    }

    public List<Class> getClassesByGradeLevel(Integer gradeLevel) {
        return classRepository.findByGradeLevel(gradeLevel);
    }

    public List<Class> getClassesByAcademicYear(String academicYear) {
        return classRepository.findByAcademicYear(academicYear);
    }

    public List<Class> searchClassesByName(String name) {
        return classRepository.searchByName(name);
    }

    public List<Class> getClassesByStudentId(Long studentId) {
        return classRepository.findByStudentId(studentId);
    }

    public List<Class> getClassesByTeacherId(Long teacherId) {
        return classRepository.findByTeacherId(teacherId);
    }

    public Class updateClass(Long id, @Valid Class classDetails) {
        Class clazz = classRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Class not found with id: " + id));
        
        clazz.setClassName(classDetails.getClassName());
        clazz.setDescription(classDetails.getDescription());
        clazz.setGradeLevel(classDetails.getGradeLevel());
        clazz.setAcademicYear(classDetails.getAcademicYear());
        clazz.setMaxStudents(classDetails.getMaxStudents());
        clazz.setStatus(classDetails.getStatus());
        
        return classRepository.save(clazz);
    }

    public void deleteClass(Long id) {
        if (!classRepository.existsById(id)) {
            throw new EntityNotFoundException("Class not found with id: " + id);
        }
        classRepository.deleteById(id);
    }

    public Class updateClassStatus(Long id, Class.ClassStatus status) {
        Class clazz = classRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Class not found with id: " + id));
        clazz.setStatus(status);
        return classRepository.save(clazz);
    }

    public Class addStudentToClass(Long classId, Long studentId) {
        Class clazz = classRepository.findById(classId)
                .orElseThrow(() -> new EntityNotFoundException("Class not found with id: " + classId));
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new EntityNotFoundException("Student not found with id: " + studentId));
        
        if (clazz.getStudents().size() >= clazz.getMaxStudents()) {
            throw new IllegalStateException("Class is full. Max students: " + clazz.getMaxStudents());
        }
        
        clazz.getStudents().add(student);
        student.getClasses().add(clazz);
        return classRepository.save(clazz);
    }

    public Class removeStudentFromClass(Long classId, Long studentId) {
        Class clazz = classRepository.findById(classId)
                .orElseThrow(() -> new EntityNotFoundException("Class not found with id: " + classId));
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new EntityNotFoundException("Student not found with id: " + studentId));
        
        clazz.getStudents().remove(student);
        student.getClasses().remove(clazz);
        return classRepository.save(clazz);
    }

    public Class addTeacherToClass(Long classId, Long teacherId) {
        Class clazz = classRepository.findById(classId)
                .orElseThrow(() -> new EntityNotFoundException("Class not found with id: " + classId));
        Teacher teacher = teacherRepository.findById(teacherId)
                .orElseThrow(() -> new EntityNotFoundException("Teacher not found with id: " + teacherId));
        
        clazz.getTeachers().add(teacher);
        teacher.getClasses().add(clazz);
        return classRepository.save(clazz);
    }

    public Class removeTeacherFromClass(Long classId, Long teacherId) {
        Class clazz = classRepository.findById(classId)
                .orElseThrow(() -> new EntityNotFoundException("Class not found with id: " + classId));
        Teacher teacher = teacherRepository.findById(teacherId)
                .orElseThrow(() -> new EntityNotFoundException("Teacher not found with id: " + teacherId));
        
        clazz.getTeachers().remove(teacher);
        teacher.getClasses().remove(clazz);
        return classRepository.save(clazz);
    }
}
