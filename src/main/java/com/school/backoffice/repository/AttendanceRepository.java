package com.school.backoffice.repository;

import com.school.backoffice.model.Attendance;
import com.school.backoffice.model.Class;
import com.school.backoffice.model.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface AttendanceRepository extends JpaRepository<Attendance, Long> {
    Optional<Attendance> findByStudentAndClassAndDate(Student student, Class clazz, LocalDate date);
    
    List<Attendance> findByStudent(Student student);
    
    List<Attendance> findByClass(Class clazz);
    
    List<Attendance> findByClassAndDate(Class clazz, LocalDate date);
    
    List<Attendance> findByStudentAndDateBetween(Student student, LocalDate startDate, LocalDate endDate);
    
    List<Attendance> findByClassAndDateBetween(Class clazz, LocalDate startDate, LocalDate endDate);
    
    @Query("SELECT a FROM Attendance a WHERE a.student.id = :studentId AND a.clazz.id = :classId AND a.date = :date")
    Optional<Attendance> findByStudentIdAndClassIdAndDate(@Param("studentId") Long studentId, @Param("classId") Long classId, @Param("date") LocalDate date);
    
    @Query("SELECT COUNT(a) FROM Attendance a WHERE a.clazz = :clazz AND a.date = :date AND a.status = 'PRESENT'")
    long countPresentByClassAndDate(@Param("clazz") Class clazz, @Param("date") LocalDate date);
    
    @Query("SELECT COUNT(a) FROM Attendance a WHERE a.clazz = :clazz AND a.date = :date")
    long countTotalByClassAndDate(@Param("clazz") Class clazz, @Param("date") LocalDate date);
}
