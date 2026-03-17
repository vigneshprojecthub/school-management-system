package com.schoolerp.service;

import com.schoolerp.dto.request.FeeStructureRequest;
import com.schoolerp.dto.request.GenerateFeesRequest;
import com.schoolerp.entity.*;
import com.schoolerp.exception.*;
import com.schoolerp.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class FeeService {

    private final FeeStructureRepository feeStructureRepository;
    private final StudentFeeRepository   studentFeeRepository;
    private final StudentRepository      studentRepository;
    private final ClassEntityRepository  classEntityRepository;
    private final AcademicYearRepository academicYearRepository;
    private final NotificationService    notificationService;

    @Value("${fees.late-fee-percentage-per-month:2.0}")
    private double lateFeePercentage;

    // ── Create fee structure ──────────────────────────────────────────────────

    @Transactional
    public FeeStructure createStructure(FeeStructureRequest req, User createdBy) {
        ClassEntity cls = classEntityRepository.findById(req.getClassId())
                .orElseThrow(() -> new EntityNotFoundException("Class", req.getClassId()));
        AcademicYear year = academicYearRepository.findById(req.getAcademicYearId())
                .orElseThrow(() -> new EntityNotFoundException("AcademicYear", req.getAcademicYearId()));

        FeeStructure structure = FeeStructure.builder()
                .name(req.getName())
                .classEntity(cls)
                .academicYear(year)
                .frequency(req.getFrequency())
                .createdBy(createdBy)
                .components(new ArrayList<>())
                .build();

        req.getComponents().forEach(c -> {
            FeeComponent comp = FeeComponent.builder()
                    .feeStructure(structure)
                    .componentName(c.getComponentName())
                    .amount(c.getAmount())
                    .optional(c.isOptional())
                    .build();
            structure.getComponents().add(comp);
        });

        return feeStructureRepository.save(structure);
    }

    // ── Generate fees for class ───────────────────────────────────────────────

    @Transactional
    public Map<String, Object> generateFeesForClass(GenerateFeesRequest req, User createdBy) {
        ClassEntity cls = classEntityRepository.findById(req.getClassId())
                .orElseThrow(() -> new EntityNotFoundException("Class", req.getClassId()));

        AcademicYear currentYear = academicYearRepository.findByCurrent(true)
                .orElseThrow(() -> new BusinessException("No active academic year configured."));

        FeeStructure structure = feeStructureRepository
                .findByClassEntityIdAndAcademicYearId(req.getClassId(), currentYear.getId())
                .orElseThrow(() -> new BusinessException("No fee structure found for this class."));

        List<Student> students = studentRepository
                .findByClassEntityIdAndStatus(req.getClassId(), Student.StudentStatus.ACTIVE);

        BigDecimal totalAmount = structure.getComponents().stream()
                .map(FeeComponent::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        LocalDate dueDate = LocalDate.of(req.getYear(),
                req.getMonth() != null ? req.getMonth() : LocalDate.now().getMonthValue(), 10);

        int generated = 0, skipped = 0;

        for (Student student : students) {
            // idempotent check
            Optional<StudentFee> existing = studentFeeRepository
                    .findByStudentIdAndFeeStructureIdAndMonthAndYear(
                            student.getId(), structure.getId(), req.getMonth(), req.getYear());
            if (existing.isPresent()) { skipped++; continue; }

            StudentFee fee = StudentFee.builder()
                    .student(student)
                    .feeStructure(structure)
                    .academicYear(currentYear)
                    .month(req.getMonth())
                    .year(req.getYear())
                    .dueDate(dueDate)
                    .totalAmount(totalAmount)
                    .discount(BigDecimal.ZERO)
                    .lateFee(BigDecimal.ZERO)
                    .netAmount(totalAmount)
                    .status(StudentFee.FeeStatus.PENDING)
                    .createdBy(createdBy)
                    .build();
            studentFeeRepository.save(fee);
            generated++;
        }

        return Map.of(
                "classId",    req.getClassId(),
                "className",  cls.getFullName(),
                "generated",  generated,
                "skipped",    skipped,
                "totalStudents", students.size()
        );
    }

    // ── Student fee statement ─────────────────────────────────────────────────

    public Map<String, Object> getStudentStatement(Long studentId, Long academicYearId) {
        List<StudentFee> fees = studentFeeRepository.findByStudentIdAndAcademicYearId(studentId, academicYearId);

        BigDecimal totalBilled = fees.stream()
                .map(StudentFee::getNetAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalPaid = fees.stream()
                .filter(f -> f.getStatus() == StudentFee.FeeStatus.PAID)
                .map(StudentFee::getNetAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal pending = totalBilled.subtract(totalPaid);

        return Map.of(
                "studentId",    studentId,
                "totalBilled",  totalBilled,
                "totalPaid",    totalPaid,
                "pending",      pending,
                "fees",         fees
        );
    }

    // ── Apply late fee ─────────────────────────────────────────────────────────

    @Transactional
    public int applyLateFeesToOverdue() {
        List<StudentFee> overdue = studentFeeRepository.findOverdueFees(LocalDate.now());
        int updated = 0;

        for (StudentFee fee : overdue) {
            if (fee.getStatus() == StudentFee.FeeStatus.OVERDUE) continue;

            long daysOverdue = LocalDate.now().toEpochDay() - fee.getDueDate().toEpochDay();
            long monthsOverdue = Math.max(1, daysOverdue / 30);
            BigDecimal lateFee = fee.getTotalAmount()
                    .multiply(BigDecimal.valueOf(lateFeePercentage / 100.0 * monthsOverdue))
                    .setScale(2, RoundingMode.HALF_UP);

            fee.setLateFee(lateFee);
            fee.setNetAmount(fee.getTotalAmount().subtract(fee.getDiscount()).add(lateFee));
            fee.setStatus(StudentFee.FeeStatus.OVERDUE);
            studentFeeRepository.save(fee);
            updated++;
        }

        return updated;
    }

    // ── Waive fee ─────────────────────────────────────────────────────────────

    @Transactional
    public StudentFee waive(Long feeId) {
        StudentFee fee = studentFeeRepository.findById(feeId)
                .orElseThrow(() -> new EntityNotFoundException("StudentFee", feeId));
        fee.setStatus(StudentFee.FeeStatus.WAIVED);
        return studentFeeRepository.save(fee);
    }

    public List<StudentFee> getStudentFees(Long studentId) {
        return studentFeeRepository.findByStudentId(studentId);
    }

    public List<FeeStructure> getAllStructures() {
        return feeStructureRepository.findAll();
    }

    public FeeStructure getStructureForClass(Long classId) {
        AcademicYear year = academicYearRepository.findByCurrent(true)
                .orElseThrow(() -> new BusinessException("No active academic year."));
        return feeStructureRepository.findByClassEntityIdAndAcademicYearId(classId, year.getId())
                .orElseThrow(() -> new BusinessException("No fee structure for class " + classId));
    }
}
