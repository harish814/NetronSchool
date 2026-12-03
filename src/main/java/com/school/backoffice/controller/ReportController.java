package com.school.backoffice.controller;

import com.school.backoffice.model.*;
import com.school.backoffice.model.Class;
import com.school.backoffice.repository.*;
import com.school.backoffice.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.annotation.CrossOrigin;
import jakarta.persistence.EntityNotFoundException;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/reports")
@CrossOrigin(origins = "*")
public class ReportController {

    private final StudentRepository studentRepository;
    private final TeacherRepository teacherRepository;
    private final ClassRepository classRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final AttendanceRepository attendanceRepository;
    private final GradeRepository gradeRepository;
    private final StudentService studentService;
    private final ClassService classService;
    private final GradeService gradeService;
    private final AttendanceService attendanceService;

    @Autowired
    public ReportController(StudentRepository studentRepository,
                          TeacherRepository teacherRepository,
                          ClassRepository classRepository,
                          EnrollmentRepository enrollmentRepository,
                          AttendanceRepository attendanceRepository,
                          GradeRepository gradeRepository,
                          StudentService studentService,
                          ClassService classService,
                          GradeService gradeService,
                          AttendanceService attendanceService) {
        this.studentRepository = studentRepository;
        this.teacherRepository = teacherRepository;
        this.classRepository = classRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.attendanceRepository = attendanceRepository;
        this.gradeRepository = gradeRepository;
        this.studentService = studentService;
        this.classService = classService;
        this.gradeService = gradeService;
        this.attendanceService = attendanceService;
    }

    @GetMapping("/dashboard")
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    public ResponseEntity<DashboardReport> getDashboardReport() {
        long totalStudents = studentRepository.count();
        long totalTeachers = teacherRepository.count();
        long totalClasses = classRepository.count();
        long activeEnrollments = enrollmentRepository.countByStatus(Enrollment.EnrollmentStatus.ENROLLED);
        
        LocalDate today = LocalDate.now();
        // Fixed: countTotalByClassAndDate requires a Class parameter, so we'll skip this for now
        // long todayAttendance = attendanceRepository.countTotalByClassAndDate(null, today);
        
        Map<String, Long> studentsByStatus = Arrays.stream(Student.StudentStatus.values())
                .collect(Collectors.toMap(
                    Enum::name,
                    status -> studentRepository.countByStatus(status)
                ));

        Map<String, Long> teachersByStatus = Arrays.stream(Teacher.TeacherStatus.values())
                .collect(Collectors.toMap(
                    Enum::name,
                    status -> teacherRepository.countByStatus(status)
                ));

        Map<String, Long> classesByStatus = Arrays.stream(Class.ClassStatus.values())
                .collect(Collectors.toMap(
                    Enum::name,
                    status -> classRepository.countByStatus(status)
                ));

        DashboardReport report = new DashboardReport(
            totalStudents,
            totalTeachers,
            totalClasses,
            activeEnrollments,
            studentsByStatus,
            teachersByStatus,
            classesByStatus,
            LocalDate.now()
        );

        return ResponseEntity.ok(report);
    }

    @GetMapping("/student/{studentId}/academic")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER', 'STAFF') or @studentSecurity.isOwner(#studentId, authentication)")
    public ResponseEntity<StudentAcademicReport> getStudentAcademicReport(@PathVariable Long studentId) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new EntityNotFoundException("Student not found with id: " + studentId));

        List<Enrollment> enrollments = enrollmentRepository.findByStudent(student);
        List<Grade> grades = gradeRepository.findByStudent(student);
        List<Attendance> attendanceRecords = attendanceRepository.findByStudent(student);

        // Current enrollments
        List<Enrollment> currentEnrollments = enrollments.stream()
                .filter(e -> e.getStatus() == Enrollment.EnrollmentStatus.ENROLLED)
                .toList();

        // Grade summary by class
        Map<Long, ClassGradeSummary> classGradeSummaries = new HashMap<>();
        for (Enrollment enrollment : currentEnrollments) {
            Class clazz = enrollment.getClazz();
            List<Grade> classGrades = grades.stream()
                    .filter(g -> g.getClazz().getId().equals(clazz.getId()))
                    .toList();
            
            if (!classGrades.isEmpty()) {
                double avgPercentage = classGrades.stream()
                        .mapToDouble(g -> g.getPercentage().doubleValue())
                        .average()
                        .orElse(0.0);
                
                classGradeSummaries.put(clazz.getId(), new ClassGradeSummary(
                    clazz.getClassName(),
                    clazz.getGradeLevel(),
                    classGrades.size(),
                    avgPercentage,
                    calculateLetterGrade(avgPercentage)
                ));
            }
        }

        // Attendance summary
        long totalAttendanceRecords = attendanceRecords.size();
        long presentCount = attendanceRecords.stream()
                .filter(a -> a.getStatus() == Attendance.AttendanceStatus.PRESENT ||
                           a.getStatus() == Attendance.AttendanceStatus.LATE ||
                           a.getStatus() == Attendance.AttendanceStatus.TARDY)
                .count();
        double attendanceRate = totalAttendanceRecords > 0 ? (double) presentCount / totalAttendanceRecords * 100 : 0.0;

        StudentAcademicReport report = new StudentAcademicReport(
            student.getId(),
            student.getFirstName() + " " + student.getLastName(),
            student.getEmail(),
            student.getDateOfBirth(),
            currentEnrollments.size(),
            classGradeSummaries,
            totalAttendanceRecords,
            presentCount,
            attendanceRate,
            LocalDate.now()
        );

        return ResponseEntity.ok(report);
    }

    @GetMapping("/class/{classId}/summary")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER', 'STAFF')")
    public ResponseEntity<ClassSummaryReport> getClassSummaryReport(@PathVariable Long classId) {
        Class clazz = classRepository.findById(classId)
                .orElseThrow(() -> new EntityNotFoundException("Class not found with id: " + classId));

        List<Enrollment> enrollments = enrollmentRepository.findByClazz(clazz);
        List<Grade> grades = gradeRepository.findByClazz(clazz);
        List<Attendance> attendanceRecords = attendanceRepository.findByClazz(clazz);

        long enrolledStudents = enrollments.stream()
                .filter(e -> e.getStatus() == Enrollment.EnrollmentStatus.ENROLLED)
                .count();

        long waitlistedStudents = enrollments.stream()
                .filter(e -> e.getStatus() == Enrollment.EnrollmentStatus.WAITLISTED)
                .count();

        // Grade distribution
        Map<Grade.GradeType, List<Grade>> gradesByType = grades.stream()
                .collect(Collectors.groupingBy(Grade::getType));

        Map<Grade.GradeType, Double> averageByType = new HashMap<>();
        for (Map.Entry<Grade.GradeType, List<Grade>> entry : gradesByType.entrySet()) {
            double avg = entry.getValue().stream()
                    .mapToDouble(g -> g.getPercentage().doubleValue())
                    .average()
                    .orElse(0.0);
            averageByType.put(entry.getKey(), avg);
        }

        // Attendance rate for last 30 days
        LocalDate thirtyDaysAgo = LocalDate.now().minusDays(30);
        List<Attendance> recentAttendance = attendanceRecords.stream()
                .filter(a -> a.getDate().isAfter(thirtyDaysAgo))
                .toList();
        
        long recentTotal = recentAttendance.size();
        long recentPresent = recentAttendance.stream()
                .filter(a -> a.getStatus() == Attendance.AttendanceStatus.PRESENT ||
                           a.getStatus() == Attendance.AttendanceStatus.LATE ||
                           a.getStatus() == Attendance.AttendanceStatus.TARDY)
                .count();
        double recentAttendanceRate = recentTotal > 0 ? (double) recentPresent / recentTotal * 100 : 0.0;

        ClassSummaryReport report = new ClassSummaryReport(
            clazz.getId(),
            clazz.getClassName(),
            clazz.getGradeLevel(),
            clazz.getAcademicYear(),
            clazz.getMaxStudents(),
            enrolledStudents,
            waitlistedStudents,
            grades.size(),
            averageByType,
            recentAttendanceRate,
            LocalDate.now()
        );

        return ResponseEntity.ok(report);
    }

    @GetMapping("/class/{classId}/gradebook")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER', 'STAFF')")
    public ResponseEntity<GradebookReport> getClassGradebook(@PathVariable Long classId) {
        Class clazz = classRepository.findById(classId)
                .orElseThrow(() -> new EntityNotFoundException("Class not found with id: " + classId));

        List<Enrollment> enrollments = enrollmentRepository.findByClazz(clazz);
        List<Grade> allGrades = gradeRepository.findByClazz(clazz);

        // Group grades by student
        Map<Long, List<Grade>> gradesByStudent = allGrades.stream()
                .collect(Collectors.groupingBy(g -> g.getStudent().getId()));

        List<StudentGradeSummary> studentSummaries = new ArrayList<>();
        for (Enrollment enrollment : enrollments) {
            if (enrollment.getStatus() != Enrollment.EnrollmentStatus.ENROLLED) continue;
            
            Student student = enrollment.getStudent();
            List<Grade> studentGrades = gradesByStudent.getOrDefault(student.getId(), List.of());
            
            Map<Grade.GradeType, List<Grade>> gradesByType = studentGrades.stream()
                    .collect(Collectors.groupingBy(Grade::getType));
            
            Map<Grade.GradeType, Double> avgByType = new HashMap<>();
            for (Map.Entry<Grade.GradeType, List<Grade>> entry : gradesByType.entrySet()) {
                double avg = entry.getValue().stream()
                        .mapToDouble(g -> g.getPercentage().doubleValue())
                        .average()
                        .orElse(0.0);
                avgByType.put(entry.getKey(), avg);
            }
            
            double overallAvg = studentGrades.isEmpty() ? 0.0 : 
                studentGrades.stream().mapToDouble(g -> g.getPercentage().doubleValue()).average().orElse(0.0);
            
            studentSummaries.add(new StudentGradeSummary(
                student.getId(),
                student.getFirstName() + " " + student.getLastName(),
                student.getEmail(),
                studentGrades.size(),
                overallAvg,
                calculateLetterGrade(overallAvg),
                avgByType
            ));
        }

        // Sort by overall average descending
        studentSummaries.sort((a, b) -> Double.compare(b.overallAverage(), a.overallAverage()));

        GradebookReport report = new GradebookReport(
            clazz.getId(),
            clazz.getClassName(),
            clazz.getGradeLevel(),
            clazz.getAcademicYear(),
            studentSummaries,
            LocalDate.now()
        );

        return ResponseEntity.ok(report);
    }

    @GetMapping("/attendance/summary")
    @PreAuthorize("hasAnyRole('ADMIN', 'TEACHER', 'STAFF')")
    public ResponseEntity<AttendanceSummaryReport> getAttendanceSummary(
            @RequestParam(required = false) Long classId,
            @RequestParam(required = false) LocalDate startDate,
            @RequestParam(required = false) LocalDate endDate) {
        
        LocalDate start = startDate != null ? startDate : LocalDate.now().minusDays(30);
        LocalDate end = endDate != null ? endDate : LocalDate.now();

        List<Attendance> records;
        if (classId != null) {
            Class clazz = classRepository.findById(classId)
                    .orElseThrow(() -> new EntityNotFoundException("Class not found with id: " + classId));
            // Fixed: method name is findByClazzAndDateBetween (not findByClassAndDateBetween)
            records = attendanceRepository.findByClazzAndDateBetween(clazz, start, end);
        } else {
            // This would need a custom query for all classes
            records = new ArrayList<>();
        }

        long totalRecords = records.size();
        Map<Attendance.AttendanceStatus, Long> statusCounts = records.stream()
                .collect(Collectors.groupingBy(Attendance::getStatus, Collectors.counting()));

        long presentCount = statusCounts.getOrDefault(Attendance.AttendanceStatus.PRESENT, 0L) +
                           statusCounts.getOrDefault(Attendance.AttendanceStatus.LATE, 0L) +
                           statusCounts.getOrDefault(Attendance.AttendanceStatus.TARDY, 0L);
        
        double attendanceRate = totalRecords > 0 ? (double) presentCount / totalRecords * 100 : 0.0;

        // Daily breakdown
        Map<LocalDate, DailyAttendanceSummary> dailyBreakdown = records.stream()
                .collect(Collectors.groupingBy(Attendance::getDate))
                .entrySet().stream()
                .map(entry -> {
                    LocalDate date = entry.getKey();
                    List<Attendance> dayRecords = entry.getValue();
                    long dayTotal = dayRecords.size();
                    long dayPresent = dayRecords.stream()
                            .filter(a -> a.getStatus() == Attendance.AttendanceStatus.PRESENT ||
                                       a.getStatus() == Attendance.AttendanceStatus.LATE ||
                                       a.getStatus() == Attendance.AttendanceStatus.TARDY)
                            .count();
                    return new DailyAttendanceSummary(date, dayTotal, dayPresent, 
                        dayTotal > 0 ? (double) dayPresent / dayTotal * 100 : 0.0);
                })
                .collect(Collectors.toMap(
                    DailyAttendanceSummary::date,
                    d -> d,
                    (a, b) -> a,
                    LinkedHashMap::new
                ));

        AttendanceSummaryReport report = new AttendanceSummaryReport(
            classId,
            start,
            end,
            totalRecords,
            presentCount,
            attendanceRate,
            statusCounts,
            new ArrayList<>(dailyBreakdown.values()),
            LocalDate.now()
        );

        return ResponseEntity.ok(report);
    }

    @GetMapping("/enrollment/trends")
    @PreAuthorize("hasAnyRole('ADMIN', 'STAFF')")
    public ResponseEntity<EnrollmentTrendsReport> getEnrollmentTrends(
            @RequestParam(required = false) String academicYear) {
        
        String year = academicYear != null ? academicYear : "2023-2024";
        List<Class> classes = classRepository.findByAcademicYear(year);
        
        Map<Integer, Long> enrollmentsByGrade = new HashMap<>();
        Map<String, Long> enrollmentsByMonth = new LinkedHashMap<>();
        
        for (Class clazz : classes) {
            long enrolled = enrollmentRepository.countByClazzAndStatus(clazz, Enrollment.EnrollmentStatus.ENROLLED);
            enrollmentsByGrade.merge(clazz.getGradeLevel(), enrolled, Long::sum);
        }

        // This would need a custom query for monthly trends
        // For now, return empty map
        enrollmentsByMonth.put("September", 0L);
        enrollmentsByMonth.put("October", 0L);
        enrollmentsByMonth.put("November", 0L);
        enrollmentsByMonth.put("December", 0L);
        enrollmentsByMonth.put("January", 0L);
        enrollmentsByMonth.put("February", 0L);
        enrollmentsByMonth.put("March", 0L);
        enrollmentsByMonth.put("April", 0L);
        enrollmentsByMonth.put("May", 0L);
        enrollmentsByMonth.put("June", 0L);

        EnrollmentTrendsReport report = new EnrollmentTrendsReport(
            year,
            classes.size(),
            enrollmentsByGrade,
            enrollmentsByMonth,
            LocalDate.now()
        );

        return ResponseEntity.ok(report);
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

    // Report DTOs
    public record DashboardReport(
        long totalStudents,
        long totalTeachers,
        long totalClasses,
        long activeEnrollments,
        Map<String, Long> studentsByStatus,
        Map<String, Long> teachersByStatus,
        Map<String, Long> classesByStatus,
        LocalDate generatedAt
    ) {}

    public record StudentAcademicReport(
        Long studentId,
        String studentName,
        String studentEmail,
        LocalDate dateOfBirth,
        int currentEnrollments,
        Map<Long, ClassGradeSummary> classGrades,
        long totalAttendanceRecords,
        long presentCount,
        double attendanceRate,
        LocalDate generatedAt
    ) {}

    public record ClassGradeSummary(
        String className,
        Integer gradeLevel,
        int gradeCount,
        double averagePercentage,
        String letterGrade
    ) {}

    public record ClassSummaryReport(
        Long classId,
        String className,
        Integer gradeLevel,
        String academicYear,
        Integer maxStudents,
        long enrolledStudents,
        long waitlistedStudents,
        int totalGrades,
        Map<Grade.GradeType, Double> averageByType,
        double recentAttendanceRate,
        LocalDate generatedAt
    ) {}

    public record GradebookReport(
        Long classId,
        String className,
        Integer gradeLevel,
        String academicYear,
        List<StudentGradeSummary> students,
        LocalDate generatedAt
    ) {}

    public record StudentGradeSummary(
        Long studentId,
        String studentName,
        String studentEmail,
        int gradeCount,
        double overallAverage,
        String letterGrade,
        Map<Grade.GradeType, Double> averageByType
    ) {}

    public record AttendanceSummaryReport(
        Long classId,
        LocalDate startDate,
        LocalDate endDate,
        long totalRecords,
        long presentCount,
        double attendanceRate,
        Map<Attendance.AttendanceStatus, Long> statusCounts,
        List<DailyAttendanceSummary> dailyBreakdown,
        LocalDate generatedAt
    ) {}

    public record DailyAttendanceSummary(
        LocalDate date,
        long totalRecords,
        long presentCount,
        double attendanceRate
    ) {}

    public record EnrollmentTrendsReport(
        String academicYear,
        int totalClasses,
        Map<Integer, Long> enrollmentsByGrade,
        Map<String, Long> enrollmentsByMonth,
        LocalDate generatedAt
    ) {}
}
