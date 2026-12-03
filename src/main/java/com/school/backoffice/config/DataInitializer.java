package com.school.backoffice.config;

import com.school.backoffice.model.*;
import com.school.backoffice.repository.*;
import com.school.backoffice.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

@Component
@RequiredArgsConstructor
@Profile("!test")
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final StudentRepository studentRepository;
    private final TeacherRepository teacherRepository;
    private final ClassRepository classRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final AttendanceRepository attendanceRepository;
    private final GradeRepository gradeRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(String... args) {
        // Create default admin user
        if (!userRepository.existsByUsername("admin")) {
            User admin = User.builder()
                    .username("admin")
                    .email("admin@school.edu")
                    .password(passwordEncoder.encode("admin123"))
                    .role(User.Role.ADMIN)
                    .enabled(true)
                    .accountNonExpired(true)
                    .accountNonLocked(true)
                    .credentialsNonExpired(true)
                    .build();
            userRepository.save(admin);
            System.out.println("Default admin user created: admin / admin123");
        }

        // Create sample teacher user
        if (!userRepository.existsByUsername("teacher")) {
            User teacherUser = User.builder()
                    .username("teacher")
                    .email("teacher@school.edu")
                    .password(passwordEncoder.encode("teacher123"))
                    .role(User.Role.TEACHER)
                    .enabled(true)
                    .accountNonExpired(true)
                    .accountNonLocked(true)
                    .credentialsNonExpired(true)
                    .build();
            userRepository.save(teacherUser);
        }

        // Create sample staff user
        if (!userRepository.existsByUsername("staff")) {
            User staffUser = User.builder()
                    .username("staff")
                    .email("staff@school.edu")
                    .password(passwordEncoder.encode("staff123"))
                    .role(User.Role.STAFF)
                    .enabled(true)
                    .accountNonExpired(true)
                    .accountNonLocked(true)
                    .credentialsNonExpired(true)
                    .build();
            userRepository.save(staffUser);
        }

        // Create sample students
        if (studentRepository.count() == 0) {
            createSampleStudents();
        }

        // Create sample teachers
        if (teacherRepository.count() == 0) {
            createSampleTeachers();
        }

        // Create sample classes
        if (classRepository.count() == 0) {
            createSampleClasses();
        }
    }

    private void createSampleStudents() {
        Student student1 = Student.builder()
                .firstName("John")
                .lastName("Smith")
                .email("john.smith@student.edu")
                .dateOfBirth(LocalDate.of(2010, 5, 15))
                .phoneNumber("555-0101")
                .address("123 Main St, Springfield")
                .enrollmentDate(LocalDate.of(2023, 9, 1))
                .status(Student.StudentStatus.ACTIVE)
                .build();

        Student student2 = Student.builder()
                .firstName("Emily")
                .lastName("Johnson")
                .email("emily.johnson@student.edu")
                .dateOfBirth(LocalDate.of(2010, 8, 22))
                .phoneNumber("555-0102")
                .address("456 Oak Ave, Springfield")
                .enrollmentDate(LocalDate.of(2023, 9, 1))
                .status(Student.StudentStatus.ACTIVE)
                .build();

        Student student3 = Student.builder()
                .firstName("Michael")
                .lastName("Williams")
                .email("michael.williams@student.edu")
                .dateOfBirth(LocalDate.of(2009, 11, 3))
                .phoneNumber("555-0103")
                .address("789 Pine Rd, Springfield")
                .enrollmentDate(LocalDate.of(2022, 9, 1))
                .status(Student.StudentStatus.ACTIVE)
                .build();

        Student student4 = Student.builder()
                .firstName("Sarah")
                .lastName("Brown")
                .email("sarah.brown@student.edu")
                .dateOfBirth(LocalDate.of(2011, 2, 18))
                .phoneNumber("555-0104")
                .address("321 Elm St, Springfield")
                .enrollmentDate(LocalDate.of(2023, 9, 1))
                .status(Student.StudentStatus.ACTIVE)
                .build();

        Student student5 = Student.builder()
                .firstName("David")
                .lastName("Davis")
                .email("david.davis@student.edu")
                .dateOfBirth(LocalDate.of(2010, 7, 30))
                .phoneNumber("555-0105")
                .address("654 Maple Dr, Springfield")
                .enrollmentDate(LocalDate.of(2023, 9, 1))
                .status(Student.StudentStatus.ACTIVE)
                .build();

        studentRepository.saveAll(Set.of(student1, student2, student3, student4, student5));
        System.out.println("Sample students created");
    }

    private void createSampleTeachers() {
        Teacher teacher1 = Teacher.builder()
                .firstName("Robert")
                .lastName("Anderson")
                .email("robert.anderson@school.edu")
                .dateOfBirth(LocalDate.of(1980, 3, 12))
                .phoneNumber("555-0201")
                .address("100 Teacher Ln, Springfield")
                .hireDate(LocalDate.of(2015, 8, 15))
                .status(Teacher.TeacherStatus.ACTIVE)
                .subjects(Set.of("Mathematics", "Physics"))
                .build();

        Teacher teacher2 = Teacher.builder()
                .firstName("Jennifer")
                .lastName("Thomas")
                .email("jennifer.thomas@school.edu")
                .dateOfBirth(LocalDate.of(1985, 7, 25))
                .phoneNumber("555-0202")
                .address("200 Educator Blvd, Springfield")
                .hireDate(LocalDate.of(2018, 1, 10))
                .status(Teacher.TeacherStatus.ACTIVE)
                .subjects(Set.of("English", "Literature"))
                .build();

        Teacher teacher3 = Teacher.builder()
                .firstName("William")
                .lastName("Jackson")
                .email("william.jackson@school.edu")
                .dateOfBirth(LocalDate.of(1978, 11, 8))
                .phoneNumber("555-0203")
                .address("300 Scholar Way, Springfield")
                .hireDate(LocalDate.of(2012, 9, 1))
                .status(Teacher.TeacherStatus.ACTIVE)
                .subjects(Set.of("History", "Geography"))
                .build();

        Teacher teacher4 = Teacher.builder()
                .firstName("Lisa")
                .lastName("White")
                .email("lisa.white@school.edu")
                .dateOfBirth(LocalDate.of(1990, 4, 17))
                .phoneNumber("555-0204")
                .address("400 Academic Ct, Springfield")
                .hireDate(LocalDate.of(2020, 8, 20))
                .status(Teacher.TeacherStatus.ACTIVE)
                .subjects(Set.of("Biology", "Chemistry"))
                .build();

        teacherRepository.saveAll(Set.of(teacher1, teacher2, teacher3, teacher4));
        System.out.println("Sample teachers created");
    }

    private void createSampleClasses() {
        Teacher teacher1 = teacherRepository.findByEmail("robert.anderson@school.edu").orElseThrow();
        Teacher teacher2 = teacherRepository.findByEmail("jennifer.thomas@school.edu").orElseThrow();
        Teacher teacher3 = teacherRepository.findByEmail("william.jackson@school.edu").orElseThrow();
        Teacher teacher4 = teacherRepository.findByEmail("lisa.white@school.edu").orElseThrow();

        com.school.backoffice.model.Class mathClass = com.school.backoffice.model.Class.builder()
                .className("Mathematics 101")
                .description("Introduction to Algebra and Geometry")
                .gradeLevel(10)
                .academicYear("2023-2024")
                .maxStudents(30)
                .status(com.school.backoffice.model.Class.ClassStatus.ACTIVE)
                .teachers(new HashSet<>(Set.of(teacher1)))
                .build();

        com.school.backoffice.model.Class englishClass = com.school.backoffice.model.Class.builder()
                .className("English Literature")
                .description("Classic and Contemporary Literature Analysis")
                .gradeLevel(10)
                .academicYear("2023-2024")
                .maxStudents(25)
                .status(com.school.backoffice.model.Class.ClassStatus.ACTIVE)
                .teachers(new HashSet<>(Set.of(teacher2)))
                .build();

        com.school.backoffice.model.Class historyClass = com.school.backoffice.model.Class.builder()
                .className("World History")
                .description("Global Historical Events and Civilizations")
                .gradeLevel(10)
                .academicYear("2023-2024")
                .maxStudents(30)
                .status(com.school.backoffice.model.Class.ClassStatus.ACTIVE)
                .teachers(new HashSet<>(Set.of(teacher3)))
                .build();

        com.school.backoffice.model.Class scienceClass = com.school.backoffice.model.Class.builder()
                .className("Biology")
                .description("Cell Biology, Genetics, and Ecology")
                .gradeLevel(10)
                .academicYear("2023-2024")
                .maxStudents(28)
                .status(com.school.backoffice.model.Class.ClassStatus.ACTIVE)
                .teachers(new HashSet<>(Set.of(teacher4)))
                .build();

        com.school.backoffice.model.Class physicsClass = com.school.backoffice.model.Class.builder()
                .className("Physics")
                .description("Mechanics, Thermodynamics, and Waves")
                .gradeLevel(11)
                .academicYear("2023-2024")
                .maxStudents(25)
                .status(com.school.backoffice.model.Class.ClassStatus.ACTIVE)
                .teachers(new HashSet<>(Set.of(teacher1)))
                .build();

        classRepository.saveAll(Set.of(mathClass, englishClass, historyClass, scienceClass, physicsClass));
        System.out.println("Sample classes created");
    }
}
