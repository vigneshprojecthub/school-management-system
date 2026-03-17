package com.schoolerp;

import com.schoolerp.entity.*;
import com.schoolerp.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.*;

@Slf4j
@Component
@Profile("test")
@RequiredArgsConstructor
public class TestDataInitializer implements CommandLineRunner {

    private final UserRepository         userRepository;
    private final RoleRepository         roleRepository;
    private final AcademicYearRepository academicYearRepository;
    private final ClassEntityRepository  classEntityRepository;
    private final StudentRepository      studentRepository;
    private final TeacherRepository      teacherRepository;
    private final PasswordEncoder        passwordEncoder;

    @Override
    public void run(String... args) {
        if (userRepository.count() > 0) return; // already seeded

        log.info("Seeding test data...");

        // Roles
        Map<String, Role> roles = new HashMap<>();
        for (String name : List.of("TRUST","ADMIN","TEACHER","STAFF","STUDENT","PARENT")) {
            roles.put(name, roleRepository.save(Role.builder().name(name).build()));
        }

        // Academic year
        AcademicYear year = academicYearRepository.save(AcademicYear.builder()
                .name("2024-25")
                .startDate(LocalDate.of(2024, 4, 1))
                .endDate(LocalDate.of(2025, 3, 31))
                .current(true)
                .build());

        // Admin user
        User admin = userRepository.save(User.builder()
                .email("admin@school.com")
                .passwordHash(passwordEncoder.encode("Admin@123"))
                .fullName("School Admin")
                .phone("9876543210")
                .active(true)
                .roles(new HashSet<>(Set.of(roles.get("ADMIN"))))
                .build());

        // Trust user
        userRepository.save(User.builder()
                .email("trust@school.com")
                .passwordHash(passwordEncoder.encode("Trust@123"))
                .fullName("Trust Member")
                .active(true)
                .roles(new HashSet<>(Set.of(roles.get("TRUST"))))
                .build());

        // Teacher user
        User teacherUser = userRepository.save(User.builder()
                .email("teacher@school.com")
                .passwordHash(passwordEncoder.encode("Teacher@123"))
                .fullName("Raj Sharma")
                .phone("9123456780")
                .active(true)
                .roles(new HashSet<>(Set.of(roles.get("TEACHER"))))
                .build());

        // Class
        ClassEntity cls = classEntityRepository.save(ClassEntity.builder()
                .name("10")
                .section("A")
                .academicYear(year)
                .build());

        // Teacher
        teacherRepository.save(Teacher.builder()
                .user(teacherUser)
                .employeeCode("T001")
                .department("Mathematics")
                .designation("Senior Teacher")
                .joiningDate(LocalDate.of(2020, 6, 1))
                .experienceYears(5)
                .classEntity(cls)
                .classTeacher(true)
                .build());

        // Student user
        User studentUser = userRepository.save(User.builder()
                .email("st-2024-0001@student.school.com")
                .passwordHash(passwordEncoder.encode("Student@123"))
                .fullName("Arjun Kumar")
                .active(true)
                .roles(new HashSet<>(Set.of(roles.get("STUDENT"))))
                .build());

        // Parent user
        User parentUser = userRepository.save(User.builder()
                .email("parent@school.com")
                .passwordHash(passwordEncoder.encode("Parent@123"))
                .fullName("Rajesh Kumar")
                .phone("9988776655")
                .active(true)
                .roles(new HashSet<>(Set.of(roles.get("PARENT"))))
                .build());

        // Student record
        Student student = studentRepository.save(Student.builder()
                .user(studentUser)
                .admissionNumber("ST-2024-0001")
                .dateOfBirth(LocalDate.of(2008, 5, 15))
                .gender(Student.Gender.MALE)
                .classEntity(cls)
                .rollNumber(1)
                .admissionDate(LocalDate.of(2024, 4, 1))
                .status(Student.StudentStatus.ACTIVE)
                .build());

        log.info("Test data seeded: admin, trust, teacher, student, parent users + 1 class");
    }
}
