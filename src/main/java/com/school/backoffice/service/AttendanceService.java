package com.school.backoffice.service;

import com.school.backoffice.model.Attendance;
import com.school.backoffice.model.Class;
import com.school.backoffice.model.Student;
import com.school.backoffice.repository.AttendanceRepository;
import com.school.backoffice.repository.ClassRepository;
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
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

@Service
@Validated
@Transactional
public class AttendanceService {
    private final AttendanceRepository attendanceRepository;
    private final StudentRepository studentRepository;
    private final ClassRepository classRepository;

    @Autowired
    public AttendanceService(AttendanceRepository attendanceRepository,
                           StudentRepository studentRepository,
                           ClassRepository classRepository) {
        this.attendanceRepository = attendanceRepository;
        this.studentRepository = studentRepository;
        this.classRepository = classRepository;
    }

    public Attendance recordAttendance(Long studentId, Long classId, LocalDate date, 
                                     Attendance.AttendanceStatus status, LocalTime checkInTime, 
                                     LocalTime checkOutTime, String notes) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new EntityNotFoundException("Student not found with id: " + studentId));
        Class clazz = classRepository.findById(classId)
                .orElseThrow(() -> new EntityNotFoundException("Class not found with id: " + classId));

        Optional<Attendance> existing = attendanceRepository.findByStudentAndClassAndDate(student, clazz, date);
        Attendance attendance;
        
        if (existing.isPresent()) {
            attendance = existing.get();
        } else {
            attendance = Attendance.builder()
                    .student(student)
                    .clazz(clazz)
                    .date(date)
                    .build();
        }
        
        attendance.setStatus(status);
        attendance.setCheckInTime(checkInTime);
        attendance.setCheckOutTime(checkOutTime);
        attendance.setNotes(notes);
        
        return attendanceRepository.save(attendance);
    }

    public Attendance markPresent(Long studentId, Long classId, LocalDate date) {
        return recordAttendance(studentId, classId, date, Attendance.AttendanceStatus.PRESENT, 
                              LocalTime.now(), null, null);
    }

    public Attendance markAbsent(Long studentId, Long classId, LocalDate date, String notes) {
        return recordAttendance(studentId, classId, date, Attendance.AttendanceStatus.ABSENT, 
                              null, null, notes);
    }

    public Attendance markLate(Long studentId, Long classId, LocalDate date, LocalTime checkInTime) {
        return recordAttendance(studentId, classId, date, Attendance.AttendanceStatus.LATE, 
                              checkInTime, null, null);
    }

    public Optional<Attendance> getAttendanceById(Long id) {
        return attendanceRepository.findById(id);
    }

    public List<Attendance> getAttendanceByStudent(Long studentId) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new EntityNotFoundException("Student not found with id: " + studentId));
        return attendanceRepository.findByStudent(student);
    }

    public List<Attendance> getAttendanceByClass(Long classId) {
        Class clazz = classRepository.findById(classId)
                .orElseThrow(() -> new EntityNotFoundException("Class not found with id: " + classId));
        return attendanceRepository.findByClass(clazz);
    }

    public List<Attendance> getAttendanceByClassAndDate(Long classId, LocalDate date) {
        Class clazz = classRepository.findById(classId)
                .orElseThrow(() -> new EntityNotFoundException("Class not found with id: " + classId));
        return attendanceRepository.findByClassAndDate(clazz, date);
    }

    public List<Attendance> getAttendanceByStudentAndDateRange(Long studentId, LocalDate startDate, LocalDate endDate) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new EntityNotFoundException("Student not found with id: " + studentId));
        return attendanceRepository.findByStudentAndDateBetween(student, startDate, endDate);
    }

    public List<Attendance> getAttendanceByClassAndDateRange(Long classId, LocalDate startDate, LocalDate endDate) {
        Class clazz = classRepository.findById(classId)
                .orElseThrow(() -> new EntityNotFoundException("Class not found with id: " + classId));
        return attendanceRepository.findByClassAndDateBetween(clazz, startDate, endDate);
    }

    public Page<Attendance> getAllAttendance(Pageable pageable) {
        return attendanceRepository.findAll(pageable);
    }

    public double getAttendanceRate(Long studentId, Long classId, LocalDate startDate, LocalDate endDate) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new EntityNotFoundException("Student not found with id: " + studentId));
        Class clazz = classRepository.findById(classId)
                .orElseThrow(() -> new EntityNotFoundException("Class not found with id: " + classId));
        
        List<Attendance> records = attendanceRepository.findByStudentAndDateBetween(student, startDate, endDate)
                .stream()
                .filter(a -> a.getClazz().getId().equals(classId))
                .toList();
        
        if (records.isEmpty()) return 0.0;
        
        long presentCount = records.stream()
                .filter(a -> a.getStatus() == Attendance.AttendanceStatus.PRESENT || 
                           a.getStatus() == Attendance.AttendanceStatus.LATE ||
                           a.getStatus() == Attendance.AttendanceStatus.TARDY)
                .count();
        
        return (double) presentCount / records.size() * 100;
    }

    public void deleteAttendance(Long id) {
        if (!attendanceRepository.existsById(id)) {
            throw new EntityNotFoundException("Attendance record not found with id: " + id);
        }
        attendanceRepository.deleteById(id);
    }
}
