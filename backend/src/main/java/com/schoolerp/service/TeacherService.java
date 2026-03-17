package com.schoolerp.service;

import com.schoolerp.dto.request.CreateTeacherRequest;
import com.schoolerp.entity.*;
import com.schoolerp.exception.*;
import com.schoolerp.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
@RequiredArgsConstructor
public class TeacherService {

    private final TeacherRepository     teacherRepository;
    private final UserRepository        userRepository;
    private final RoleRepository        roleRepository;
    private final ClassEntityRepository classEntityRepository;
    private final PasswordEncoder       passwordEncoder;

    @Transactional
    public Teacher create(CreateTeacherRequest req) {
        if (userRepository.existsByEmail(req.getEmail())) {
            throw new DuplicateResourceException("Email already exists: " + req.getEmail());
        }
        if (teacherRepository.existsByEmployeeCode(req.getEmployeeCode())) {
            throw new DuplicateResourceException("Employee code already exists: " + req.getEmployeeCode());
        }

        Role role = roleRepository.findByName("TEACHER")
                .orElseThrow(() -> new EntityNotFoundException("Role TEACHER not found"));

        User user = User.builder()
                .email(req.getEmail())
                .passwordHash(passwordEncoder.encode("Teacher@" + req.getEmployeeCode()))
                .fullName(req.getFullName())
                .phone(req.getPhone())
                .active(true)
                .roles(new HashSet<>(Set.of(role)))
                .build();
        userRepository.save(user);

        ClassEntity cls = null;
        if (req.getClassId() != null) {
            cls = classEntityRepository.findById(req.getClassId())
                    .orElseThrow(() -> new EntityNotFoundException("Class", req.getClassId()));
        }

        Teacher teacher = Teacher.builder()
                .user(user)
                .employeeCode(req.getEmployeeCode())
                .department(req.getDepartment())
                .designation(req.getDesignation())
                .qualification(req.getQualification())
                .experienceYears(req.getExperienceYears())
                .joiningDate(req.getJoiningDate())
                .classTeacher(req.isClassTeacher())
                .classEntity(cls)
                .build();
        return teacherRepository.save(teacher);
    }

    public Teacher findById(Long id) {
        return teacherRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Teacher", id));
    }

    public Teacher findByUserId(Long userId) {
        return teacherRepository.findByUserId(userId)
                .orElseThrow(() -> new EntityNotFoundException("Teacher not found for user: " + userId));
    }

    public Page<Teacher> findAll(Pageable pageable) {
        return teacherRepository.findAll(pageable);
    }

    public Map<String, Object> getDashboard(Long teacherId) {
        Teacher teacher = findById(teacherId);
        Map<String, Object> dash = new LinkedHashMap<>();
        dash.put("teacherName", teacher.getUser().getFullName());
        dash.put("employeeCode", teacher.getEmployeeCode());
        dash.put("department", teacher.getDepartment());
        dash.put("isClassTeacher", teacher.isClassTeacher());
        if (teacher.getClassEntity() != null) {
            dash.put("classAssigned", teacher.getClassEntity().getFullName());
        }
        return dash;
    }
}
