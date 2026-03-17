package com.schoolerp.service;

import com.schoolerp.entity.*;
import com.schoolerp.exception.*;
import com.schoolerp.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.*;

@Service
@RequiredArgsConstructor
public class StaffService {

    private final StaffRepository  staffRepository;
    private final UserRepository   userRepository;
    private final RoleRepository   roleRepository;
    private final PasswordEncoder  passwordEncoder;

    @Transactional
    public Staff create(String email, String fullName, String phone,
                        String employeeCode, Staff.Department department,
                        String designation, LocalDate joiningDate) {
        if (userRepository.existsByEmail(email))
            throw new DuplicateResourceException("Email already exists: " + email);
        if (staffRepository.existsByEmployeeCode(employeeCode))
            throw new DuplicateResourceException("Employee code already exists: " + employeeCode);

        Role role = roleRepository.findByName("STAFF")
                .orElseThrow(() -> new EntityNotFoundException("Role STAFF not found"));

        User user = User.builder()
                .email(email)
                .passwordHash(passwordEncoder.encode("Staff@" + employeeCode))
                .fullName(fullName)
                .phone(phone)
                .active(true)
                .roles(new HashSet<>(Set.of(role)))
                .build();
        userRepository.save(user);

        Staff staff = Staff.builder()
                .user(user)
                .employeeCode(employeeCode)
                .department(department)
                .designation(designation)
                .joiningDate(joiningDate)
                .build();
        return staffRepository.save(staff);
    }

    public Staff findById(Long id) {
        return staffRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Staff", id));
    }

    public Staff findByUserId(Long userId) {
        return staffRepository.findByUserId(userId)
                .orElseThrow(() -> new EntityNotFoundException("Staff not found for user: " + userId));
    }

    public Page<Staff> findAll(Pageable pageable) {
        return staffRepository.findAll(pageable);
    }

    public Page<Staff> findByDepartment(Staff.Department department, Pageable pageable) {
        return staffRepository.findByDepartment(department, pageable);
    }

    @Transactional
    public Staff update(Long id, String designation, Staff.Department department) {
        Staff staff = findById(id);
        if (designation != null) staff.setDesignation(designation);
        if (department  != null) staff.setDepartment(department);
        return staffRepository.save(staff);
    }
}
