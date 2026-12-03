package com.school.backoffice.controller;

import com.school.backoffice.model.Attendance;
import com.school.backoffice.service.AttendanceService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@RestController
@RequestMapping("/api/attendance")
@Validated
@CrossOrigin(origins = "*")
public class AttendanceController {
    private final AttendanceService attendanceService;

    @Autowired
    public AttendanceController(AttendanceService attendanceService) {
        this.attendanceService = attendanceService;
    }

    @PostMapping
    public ResponseEntity<Attendance> recordAttendance(
            @RequestParam Long studentId,
            @RequestParam Long classId,
            @RequestParam LocalDate date,
            @RequestParam Attendance.AttendanceStatus status,
            @RequestParam(required = false) LocalTime checkInTime,
            @RequestParam(required = false) LocalTime checkOutTime,
            @RequestParam(required = false) String notes) {
        Attendance attendance = attendanceService.recordAttendance(studentId, classId, date, status, checkInTime, checkOutTime, notes);
        return new ResponseEntity<>(attendance, HttpStatus.CREATED);
    }

    @PostMapping("/present")
    public ResponseEntity<Attendance> markPresent(
            @RequestParam Long studentId,
            @RequestParam Long classId,
            @RequestParam LocalDate date) {
        Attendance attendance = attendanceService.markPresent(studentId, classId, date);
        return new ResponseEntity<>(attendance, HttpStatus.CREATED);
    }

    @PostMapping("/absent")
    public ResponseEntity<Attendance> markAbsent(
            @RequestParam Long studentId,
            @RequestParam Long classId,
            @RequestParam LocalDate date,
            @RequestParam(required = false) String notes) {
        Attendance attendance = attendanceService.markAbsent(studentId, classId, date, notes);
        return new ResponseEntity<>(attendance, HttpStatus.CREATED);
    }

    @PostMapping("/late")
    public ResponseEntity<Attendance> markLate(
            @RequestParam Long studentId,
            @RequestParam Long classId,
            @RequestParam LocalDate date,
            @RequestParam LocalTime checkInTime) {
        Attendance attendance = attendanceService.markLate(studentId, classId, date, checkInTime);
        return new ResponseEntity<>(attendance, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Attendance> getAttendanceById(@PathVariable Long id) {
        return attendanceService.getAttendanceById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping
    public ResponseEntity<Page<Attendance>> getAllAttendance(
            @PageableDefault(size = 20) Pageable pageable) {
        Page<Attendance> attendance = attendanceService.getAllAttendance(pageable);
        return ResponseEntity.ok(attendance);
    }

    @GetMapping("/student/{studentId}")
    public ResponseEntity<List<Attendance>> getAttendanceByStudent(@PathVariable Long studentId) {
        List<Attendance> attendance = attendanceService.getAttendanceByStudent(studentId);
        return ResponseEntity.ok(attendance);
    }

    @GetMapping("/class/{classId}")
    public ResponseEntity<List<Attendance>> getAttendanceByClass(@PathVariable Long classId) {
        List<Attendance> attendance = attendanceService.getAttendanceByClass(classId);
        return ResponseEntity.ok(attendance);
    }

    @GetMapping("/class/{classId}/date/{date}")
    public ResponseEntity<List<Attendance>> getAttendanceByClassAndDate(@PathVariable Long classId, @PathVariable LocalDate date) {
        List<Attendance> attendance = attendanceService.getAttendanceByClassAndDate(classId, date);
        return ResponseEntity.ok(attendance);
    }

    @GetMapping("/student/{studentId}/range")
    public ResponseEntity<List<Attendance>> getAttendanceByStudentAndDateRange(
            @PathVariable Long studentId,
            @RequestParam LocalDate startDate,
            @RequestParam LocalDate endDate) {
        List<Attendance> attendance = attendanceService.getAttendanceByStudentAndDateRange(studentId, startDate, endDate);
        return ResponseEntity.ok(attendance);
    }

    @GetMapping("/class/{classId}/range")
    public ResponseEntity<List<Attendance>> getAttendanceByClassAndDateRange(
            @PathVariable Long classId,
            @RequestParam LocalDate startDate,
            @RequestParam LocalDate endDate) {
        List<Attendance> attendance = attendanceService.getAttendanceByClassAndDateRange(classId, startDate, endDate);
        return ResponseEntity.ok(attendance);
    }

    @GetMapping("/rate")
    public ResponseEntity<Double> getAttendanceRate(
            @RequestParam Long studentId,
            @RequestParam Long classId,
            @RequestParam LocalDate startDate,
            @RequestParam LocalDate endDate) {
        double rate = attendanceService.getAttendanceRate(studentId, classId, startDate, endDate);
        return ResponseEntity.ok(rate);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteAttendance(@PathVariable Long id) {
        attendanceService.deleteAttendance(id);
        return ResponseEntity.noContent().build();
    }
}
