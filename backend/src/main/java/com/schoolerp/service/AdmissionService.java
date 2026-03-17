package com.schoolerp.service;

import com.schoolerp.dto.request.AdmissionRequest;
import com.schoolerp.dto.request.AdmissionStatusRequest;
import com.schoolerp.dto.request.CreateStudentRequest;
import com.schoolerp.entity.*;
import com.schoolerp.exception.BusinessException;
import com.schoolerp.exception.EntityNotFoundException;
import com.schoolerp.repository.*;
import com.schoolerp.util.AdmissionNumberGenerator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class AdmissionService {

    private final AdmissionRepository     admissionRepository;
    private final StudentRepository       studentRepository;
    private final UserRepository          userRepository;
    private final RoleRepository          roleRepository;
    private final ClassEntityRepository   classEntityRepository;
    private final AcademicYearRepository  academicYearRepository;
    private final AdmissionNumberGenerator admissionNumberGenerator;
    private final PasswordEncoder         passwordEncoder;
    private final NotificationService     notificationService;

    // ── Create inquiry ────────────────────────────────────────────────────────

    @Transactional
    public Admission createInquiry(AdmissionRequest req) {
        Admission admission = Admission.builder()
                .inquiryDate(LocalDate.now())
                .applicantName(req.getApplicantName())
                .dob(req.getDob())
                .gender(req.getGender())
                .classApplyingFor(req.getClassApplyingFor())
                .parentName(req.getParentName())
                .parentPhone(req.getParentPhone())
                .parentEmail(req.getParentEmail())
                .address(req.getAddress())
                .previousSchool(req.getPreviousSchool())
                .status(Admission.AdmissionStatus.INQUIRY)
                .build();
        return admissionRepository.save(admission);
    }

    // ── Update status ─────────────────────────────────────────────────────────

    @Transactional
    public Admission updateStatus(Long id, AdmissionStatusRequest req, User updatedBy) {
        Admission admission = findById(id);

        if (req.getStatus() == Admission.AdmissionStatus.APPROVED) {
            throw new BusinessException("Use the /approve endpoint to approve an admission.");
        }

        admission.setStatus(req.getStatus());
        admission.setRemarks(req.getRemarks());
        return admissionRepository.save(admission);
    }

    // ── Approve and create student ────────────────────────────────────────────

    @Transactional
    public Student approveAndCreateStudent(Long admissionId, CreateStudentRequest req, User approvedBy) {
        Admission admission = findById(admissionId);

        if (admission.getStatus() == Admission.AdmissionStatus.APPROVED) {
            throw new BusinessException("Admission already approved.");
        }

        ClassEntity classEntity = classEntityRepository.findById(req.getClassId())
                .orElseThrow(() -> new EntityNotFoundException("Class", req.getClassId()));

        // 1. Generate admission number
        AcademicYear currentYear = academicYearRepository.findByCurrent(true)
                .orElseThrow(() -> new BusinessException("No active academic year configured."));
        String admissionNumber = admissionNumberGenerator.generate(currentYear.getStartDate().getYear());

        // 2. Create user account for the student
        String tempPassword = "School@" + UUID.randomUUID().toString().substring(0, 6);
        Role studentRole = roleRepository.findByName("STUDENT")
                .orElseThrow(() -> new EntityNotFoundException("Role STUDENT not found"));

        User studentUser = User.builder()
                .email(admission.getParentEmail() != null
                        ? admissionNumber.toLowerCase() + "@student.school.com"
                        : admissionNumber.toLowerCase() + "@student.school.com")
                .passwordHash(passwordEncoder.encode(tempPassword))
                .fullName(admission.getApplicantName())
                .active(true)
                .roles(new HashSet<>(Set.of(studentRole)))
                .build();
        userRepository.save(studentUser);

        // 3. Create student record
        Student student = Student.builder()
                .user(studentUser)
                .admissionNumber(admissionNumber)
                .dateOfBirth(admission.getDob() != null ? admission.getDob() : LocalDate.of(2000, 1, 1))
                .gender(admission.getGender() != null ? admission.getGender() : Student.Gender.MALE)
                .classEntity(classEntity)
                .rollNumber(req.getRollNumber())
                .admissionDate(req.getAdmissionDate())
                .previousSchool(admission.getPreviousSchool())
                .status(Student.StudentStatus.ACTIVE)
                .build();
        studentRepository.save(student);

        // 4. Mark admission as approved
        admission.setStatus(Admission.AdmissionStatus.APPROVED);
        admission.setApprovedBy(approvedBy);
        admission.setApprovedAt(LocalDateTime.now());
        admissionRepository.save(admission);

        // 5. Notify (async)
        if (admission.getParentEmail() != null) {
            notificationService.sendEmailAsync(
                    admission.getParentEmail(),
                    "Admission Approved — " + admission.getApplicantName(),
                    buildAdmissionEmail(admission, admissionNumber, tempPassword)
            );
        }

        log.info("Student created: {} ({})", admissionNumber, admission.getApplicantName());
        return student;
    }

    // ── Queries ───────────────────────────────────────────────────────────────

    public Page<Admission> getByStatus(Admission.AdmissionStatus status, Pageable pageable) {
        return admissionRepository.findByStatus(status, pageable);
    }

    public Page<Admission> getAll(Pageable pageable) {
        return admissionRepository.findAll(pageable);
    }

    public Admission findById(Long id) {
        return admissionRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Admission", id));
    }

    // ── Email template ────────────────────────────────────────────────────────

    private String buildAdmissionEmail(Admission a, String admNo, String tempPass) {
        return String.format("""
                Dear %s,
                
                We are pleased to inform you that the admission of %s has been approved.
                
                Admission Number : %s
                Login Email      : %s
                Temporary Password: %s
                
                Please log in and change your password at your earliest convenience.
                
                Regards,
                School Administration
                """,
                a.getParentName(), a.getApplicantName(),
                admNo,
                admNo.toLowerCase() + "@student.school.com",
                tempPass);
    }
}
