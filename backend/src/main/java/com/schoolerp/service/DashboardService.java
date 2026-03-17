package com.schoolerp.service;

import com.schoolerp.entity.*;
import com.schoolerp.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private final StudentRepository    studentRepository;
    private final TeacherRepository    teacherRepository;
    private final AdmissionRepository  admissionRepository;
    private final FeePaymentRepository feePaymentRepository;
    private final StudentFeeRepository studentFeeRepository;
    private final ParentRepository     parentRepository;

    public Map<String, Object> getAdminDashboard() {
        LocalDate today = LocalDate.now();
        long totalStudents = studentRepository.countAllActive();
        long totalTeachers = teacherRepository.countAll();
        BigDecimal feeToday = feePaymentRepository.getTotalCollectedByDateRange(
                today.atStartOfDay(), today.atTime(23,59,59));
        long pendingAdmissions = admissionRepository.countByStatusAndCreatedAtBetween(
                Admission.AdmissionStatus.INQUIRY,
                today.minusDays(30).atStartOfDay(), today.atTime(23,59,59));

        List<Map<String, Object>> monthlyTrend = new ArrayList<>();
        for (int i = 5; i >= 0; i--) {
            LocalDate m = today.minusMonths(i);
            BigDecimal c = feePaymentRepository.getMonthlyCollection(m.getMonthValue(), m.getYear());
            monthlyTrend.add(Map.of("month", m.getMonth().name().substring(0,3),
                    "year", m.getYear(), "collected", c != null ? c : BigDecimal.ZERO));
        }

        Map<String, Object> dash = new LinkedHashMap<>();
        dash.put("totalStudents",     totalStudents);
        dash.put("totalTeachers",     totalTeachers);
        dash.put("feeCollectedToday", feeToday != null ? feeToday : BigDecimal.ZERO);
        dash.put("pendingAdmissions", pendingAdmissions);
        dash.put("monthlyFeeTrend",   monthlyTrend);
        dash.put("lastUpdated",       today);
        return dash;
    }

    public Map<String, Object> getTrustDashboard() {
        LocalDate today = LocalDate.now();
        BigDecimal income = feePaymentRepository.getMonthlyCollection(today.getMonthValue(), today.getYear());
        Map<String, Object> dash = new LinkedHashMap<>();
        dash.put("totalStudents", studentRepository.countAllActive());
        dash.put("totalTeachers", teacherRepository.countAll());
        dash.put("monthlyIncome", income != null ? income : BigDecimal.ZERO);
        dash.put("reportingMonth", today.getMonthValue() + "/" + today.getYear());
        return dash;
    }

    public Map<String, Object> getStudentDashboard(Long studentId) {
        List<StudentFee> fees = studentFeeRepository.findByStudentId(studentId);
        long pending = fees.stream().filter(f ->
                f.getStatus() == StudentFee.FeeStatus.PENDING ||
                f.getStatus() == StudentFee.FeeStatus.OVERDUE).count();
        BigDecimal amt = fees.stream().filter(f ->
                f.getStatus() == StudentFee.FeeStatus.PENDING ||
                f.getStatus() == StudentFee.FeeStatus.OVERDUE)
                .map(StudentFee::getNetAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
        return Map.of("pendingFeeCount", pending, "pendingFeeAmount", amt,
                      "totalFeeRecords", fees.size());
    }

    public Map<String, Object> getParentDashboard(Long parentUserId) {
        return parentRepository.findByUserId(parentUserId)
                .map(p -> getStudentDashboard(p.getStudent().getId()))
                .orElse(Map.of("message", "No child linked to this account."));
    }
}
