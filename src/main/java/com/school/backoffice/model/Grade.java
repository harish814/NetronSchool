package com.school.backoffice.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "grades")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Grade {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull(message = "Student is required")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    @NotNull(message = "Class is required")
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "class_id", nullable = false)
    private Class clazz;

    @NotNull(message = "Assignment name is required")
    @Size(max = 100, message = "Assignment name must be less than 100 characters")
    @Column(name = "assignment_name", nullable = false)
    private String assignmentName;

    @Size(max = 500, message = "Description must be less than 500 characters")
    private String description;

    @NotNull(message = "Score is required")
    @DecimalMin(value = "0.0", message = "Score must be >= 0")
    @DecimalMax(value = "100.0", message = "Score must be <= 100")
    @Column(nullable = false, precision = 5, scale = 2)
    private BigDecimal score;

    @NotNull(message = "Max score is required")
    @DecimalMin(value = "0.0", message = "Max score must be >= 0")
    @DecimalMax(value = "100.0", message = "Max score must be <= 100")
    @Column(name = "max_score", nullable = false, precision = 5, scale = 2)
    private BigDecimal maxScore = BigDecimal.valueOf(100.0);

    @Column(name = "graded_date", nullable = false)
    private LocalDate gradedDate = LocalDate.now();

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private GradeType type = GradeType.ASSIGNMENT;

    private String letterGrade;

    public enum GradeType {
        ASSIGNMENT, QUIZ, TEST, MIDTERM, FINAL, PROJECT, PARTICIPATION
    }

    public BigDecimal getPercentage() {
        if (maxScore == null || maxScore.compareTo(BigDecimal.ZERO) == 0) return BigDecimal.ZERO;
        return score.divide(maxScore, 4, RoundingMode.HALF_UP).multiply(BigDecimal.valueOf(100));
    }
}
