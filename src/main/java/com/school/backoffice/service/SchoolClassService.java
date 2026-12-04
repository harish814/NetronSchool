package com.school.backoffice.service;

import com.school.backoffice.entity.SchoolClass;
import com.school.backoffice.entity.Teacher;
import com.school.backoffice.repository.SchoolClassRepository;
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
public class SchoolClassService {

    private final SchoolClassRepository classRepository;
    private final TeacherRepository teacherRepository;

    public SchoolClass createClass(SchoolClass schoolClass) {
        if (classRepository.existsByCode(schoolClass.getCode())) {
            throw new IllegalArgumentException("Class code already exists: " + schoolClass.getCode());
        }
        
        if (schoolClass.getTeacher() != null && schoolClass.getTeacher().getTeacherId() != null) {
            Teacher teacher = teacherRepository.findById(schoolClass.getTeacher().getTeacherId())
                    .orElseThrow(() -> new IllegalArgumentException("Teacher not found with id: " + schoolClass.getTeacher().getTeacherId()));
            schoolClass.setTeacher(teacher);
        }
        
        return classRepository.save(schoolClass);
    }

    public Optional<SchoolClass> getClassById(Long id) {
        return classRepository.findById(id);
    }

    public Page<SchoolClass> getAllClasses(Pageable pageable) {
        return classRepository.findAll(pageable);
    }

    public List<SchoolClass> getAllClasses() {
        return classRepository.findAll();
    }

    public List<SchoolClass> getClassesByStatus(SchoolClass.ClassStatus status) {
        return classRepository.findByStatus(status);
    }

    public List<SchoolClass> getClassesByAcademicYear(String academicYear) {
        return classRepository.findByAcademicYear(academicYear);
    }

    public List<SchoolClass> getClassesByTeacherId(Long teacherId) {
        return classRepository.findByTeacherTeacherId(teacherId);
    }

    public List<SchoolClass> searchClasses(String query) {
        return classRepository.searchByNameOrCode(query);
    }

    public SchoolClass updateClass(Long id, SchoolClass classDetails) {
        SchoolClass schoolClass = classRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Class not found with id: " + id));
        
        if (!schoolClass.getCode().equals(classDetails.getCode()) && 
            classRepository.existsByCode(classDetails.getCode())) {
            throw new IllegalArgumentException("Class code already exists: " + classDetails.getCode());
        }
        
        schoolClass.setName(classDetails.getName());
        schoolClass.setCode(classDetails.getCode());
        schoolClass.setDescription(classDetails.getDescription());
        schoolClass.setAcademicYear(classDetails.getAcademicYear());
        schoolClass.setMaxStudents(classDetails.getMaxStudents());
        schoolClass.setStatus(classDetails.getStatus());
        
        if (classDetails.getTeacher() != null && classDetails.getTeacher().getTeacherId() != null) {
            Teacher teacher = teacherRepository.findById(classDetails.getTeacher().getTeacherId())
                    .orElseThrow(() -> new IllegalArgumentException("Teacher not found with id: " + classDetails.getTeacher().getTeacherId()));
            schoolClass.setTeacher(teacher);
        } else {
            schoolClass.setTeacher(null);
        }
        
        return classRepository.save(schoolClass);
    }

    public void deleteClass(Long id) {
        if (!classRepository.existsById(id)) {
            throw new IllegalArgumentException("Class not found with id: " + id);
        }
        classRepository.deleteById(id);
    }

    public long getClassCount() {
        return classRepository.count();
    }
}
