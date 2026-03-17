package com.schoolerp.service;

import com.schoolerp.dto.request.UpdateStudentRequest;
import com.schoolerp.entity.*;
import com.schoolerp.exception.EntityNotFoundException;
import com.schoolerp.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class StudentService {

    private final StudentRepository    studentRepository;
    private final ParentRepository     parentRepository;
    private final ClassEntityRepository classEntityRepository;
    private final StudentFeeRepository studentFeeRepository;

    @Value("${file.upload-dir:./uploads}")
    private String uploadDir;

    public Page<Student> search(String name, Long classId, Student.StudentStatus status, Pageable pageable) {
        return studentRepository.search(name, classId, status, pageable);
    }

    public Student findById(Long id) {
        return studentRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Student", id));
    }

    public Student findByUserId(Long userId) {
        return studentRepository.findByUserId(userId)
                .orElseThrow(() -> new EntityNotFoundException("Student not found for user: " + userId));
    }

    @Transactional
    public Student update(Long id, UpdateStudentRequest req) {
        Student student = findById(id);

        if (req.getPhone() != null)    student.getUser().setPhone(req.getPhone());
        if (req.getAddress() != null)  student.setAddress(req.getAddress());
        if (req.getCity() != null)     student.setCity(req.getCity());
        if (req.getState() != null)    student.setState(req.getState());
        if (req.getPincode() != null)  student.setPincode(req.getPincode());
        if (req.getBloodGroup() != null) student.setBloodGroup(req.getBloodGroup());
        if (req.getRollNumber() != null) student.setRollNumber(req.getRollNumber());

        if (req.getClassId() != null) {
            ClassEntity cls = classEntityRepository.findById(req.getClassId())
                    .orElseThrow(() -> new EntityNotFoundException("Class", req.getClassId()));
            student.setClassEntity(cls);
        }
        return studentRepository.save(student);
    }

    @Transactional
    public Map<String, String> uploadDocument(Long studentId, MultipartFile file, String documentType) throws IOException {
        Student student = findById(studentId);

        Path dir = Paths.get(uploadDir, "students", studentId.toString());
        Files.createDirectories(dir);

        String filename = documentType + "_" + System.currentTimeMillis() +
                          getExtension(Objects.requireNonNull(file.getOriginalFilename()));
        Path dest = dir.resolve(filename);
        Files.copy(file.getInputStream(), dest, StandardCopyOption.REPLACE_EXISTING);

        String path = "/uploads/students/" + studentId + "/" + filename;
        return Map.of("filePath", path, "documentType", documentType);
    }

    public Map<String, Object> getDashboardData(Long studentId) {
        Student student = findById(studentId);
        List<StudentFee> fees = studentFeeRepository.findByStudentId(studentId);

        long pendingFees = fees.stream()
                .filter(f -> f.getStatus() == StudentFee.FeeStatus.PENDING
                          || f.getStatus() == StudentFee.FeeStatus.OVERDUE)
                .count();

        Map<String, Object> dashboard = new LinkedHashMap<>();
        dashboard.put("studentName",    student.getUser().getFullName());
        dashboard.put("admissionNumber",student.getAdmissionNumber());
        dashboard.put("className",      student.getClassEntity().getFullName());
        dashboard.put("pendingFeeCount", pendingFees);
        dashboard.put("totalFees",      fees.size());
        return dashboard;
    }

    private String getExtension(String filename) {
        int dot = filename.lastIndexOf('.');
        return dot >= 0 ? filename.substring(dot) : "";
    }
}
