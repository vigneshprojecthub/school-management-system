package com.schoolerp.service;

import com.schoolerp.entity.*;
import com.schoolerp.exception.BusinessException;
import com.schoolerp.repository.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FeeServiceTest {

    @Mock FeeStructureRepository feeStructureRepository;
    @Mock StudentFeeRepository   studentFeeRepository;
    @Mock StudentRepository      studentRepository;
    @Mock ClassEntityRepository  classEntityRepository;
    @Mock AcademicYearRepository academicYearRepository;
    @Mock NotificationService    notificationService;

    @InjectMocks FeeService feeService;

    private AcademicYear currentYear;
    private ClassEntity  testClass;
    private FeeStructure testStructure;
    private Student      testStudent;

    @BeforeEach
    void setUp() {
        currentYear = AcademicYear.builder()
                .id(1L).name("2024-25")
                .startDate(LocalDate.of(2024, 4, 1))
                .endDate(LocalDate.of(2025, 3, 31))
                .current(true).build();

        testClass = ClassEntity.builder()
                .id(1L).name("10").section("A").academicYear(currentYear).build();

        FeeComponent tuition = FeeComponent.builder()
                .componentName(FeeComponent.ComponentName.TUITION)
                .amount(new BigDecimal("5000.00"))
                .optional(false).build();

        testStructure = FeeStructure.builder()
                .id(1L).name("Class 10 Monthly")
                .classEntity(testClass)
                .academicYear(currentYear)
                .frequency(FeeStructure.Frequency.MONTHLY)
                .components(List.of(tuition)).build();

        User studentUser = User.builder()
                .id(10L).email("test@test.com")
                .fullName("Test Student").build();

        testStudent = Student.builder()
                .id(1L).user(studentUser)
                .admissionNumber("ST-2024-0001")
                .classEntity(testClass)
                .status(Student.StudentStatus.ACTIVE)
                .build();
    }

    @Test
    void generateFeesForClass_createsFeesForAllActiveStudents() {
        when(classEntityRepository.findById(1L)).thenReturn(Optional.of(testClass));
        when(academicYearRepository.findByCurrent(true)).thenReturn(Optional.of(currentYear));
        when(feeStructureRepository.findByClassEntityIdAndAcademicYearId(1L, 1L))
                .thenReturn(Optional.of(testStructure));
        when(studentRepository.findByClassEntityIdAndStatus(1L, Student.StudentStatus.ACTIVE))
                .thenReturn(List.of(testStudent));
        when(studentFeeRepository.findByStudentIdAndFeeStructureIdAndMonthAndYear(
                anyLong(), anyLong(), anyInt(), anyInt()))
                .thenReturn(Optional.empty()); // not yet generated
        when(studentFeeRepository.save(any())).thenAnswer(inv -> {
            StudentFee sf = inv.getArgument(0);
            sf = StudentFee.builder()
                    .id(100L)
                    .student(sf.getStudent())
                    .feeStructure(sf.getFeeStructure())
                    .academicYear(sf.getAcademicYear())
                    .month(sf.getMonth())
                    .year(sf.getYear())
                    .totalAmount(sf.getTotalAmount())
                    .netAmount(sf.getNetAmount())
                    .status(StudentFee.FeeStatus.PENDING)
                    .dueDate(sf.getDueDate())
                    .build();
            return sf;
        });

        var req = new com.schoolerp.dto.request.GenerateFeesRequest();
        req.setClassId(1L);
        req.setMonth(11);
        req.setYear(2024);

        User admin = User.builder().id(1L).build();
        Map<String, Object> result = feeService.generateFeesForClass(req, admin);

        assertEquals(1, result.get("generated"));
        assertEquals(0, result.get("skipped"));
        verify(studentFeeRepository, times(1)).save(any(StudentFee.class));
    }

    @Test
    void generateFeesForClass_skipsAlreadyGeneratedFees() {
        when(classEntityRepository.findById(1L)).thenReturn(Optional.of(testClass));
        when(academicYearRepository.findByCurrent(true)).thenReturn(Optional.of(currentYear));
        when(feeStructureRepository.findByClassEntityIdAndAcademicYearId(1L, 1L))
                .thenReturn(Optional.of(testStructure));
        when(studentRepository.findByClassEntityIdAndStatus(1L, Student.StudentStatus.ACTIVE))
                .thenReturn(List.of(testStudent));
        when(studentFeeRepository.findByStudentIdAndFeeStructureIdAndMonthAndYear(
                anyLong(), anyLong(), anyInt(), anyInt()))
                .thenReturn(Optional.of(StudentFee.builder().id(99L).build())); // already exists

        var req = new com.schoolerp.dto.request.GenerateFeesRequest();
        req.setClassId(1L);
        req.setMonth(11);
        req.setYear(2024);

        User admin = User.builder().id(1L).build();
        Map<String, Object> result = feeService.generateFeesForClass(req, admin);

        assertEquals(0, result.get("generated"));
        assertEquals(1, result.get("skipped"));
        verify(studentFeeRepository, never()).save(any());
    }

    @Test
    void generateFeesForClass_withNoFeeStructure_throwsBusinessException() {
        when(classEntityRepository.findById(1L)).thenReturn(Optional.of(testClass));
        when(academicYearRepository.findByCurrent(true)).thenReturn(Optional.of(currentYear));
        when(feeStructureRepository.findByClassEntityIdAndAcademicYearId(1L, 1L))
                .thenReturn(Optional.empty());

        var req = new com.schoolerp.dto.request.GenerateFeesRequest();
        req.setClassId(1L);
        req.setMonth(11);
        req.setYear(2024);

        assertThrows(BusinessException.class,
                () -> feeService.generateFeesForClass(req, User.builder().id(1L).build()));
    }

    @Test
    void waive_setsFeeStatusToWaived() {
        StudentFee fee = StudentFee.builder()
                .id(1L).status(StudentFee.FeeStatus.PENDING)
                .netAmount(new BigDecimal("5000")).build();
        when(studentFeeRepository.findById(1L)).thenReturn(Optional.of(fee));
        when(studentFeeRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        StudentFee waived = feeService.waive(1L);
        assertEquals(StudentFee.FeeStatus.WAIVED, waived.getStatus());
    }

    @Test
    void applyLateFeesToOverdue_calculatesLateFeeCorrectly() {
        StudentFee overdueFee = StudentFee.builder()
                .id(1L)
                .status(StudentFee.FeeStatus.PENDING)
                .totalAmount(new BigDecimal("5000.00"))
                .discount(BigDecimal.ZERO)
                .lateFee(BigDecimal.ZERO)
                .netAmount(new BigDecimal("5000.00"))
                .dueDate(LocalDate.now().minusDays(35)) // 35 days overdue = 1 month
                .build();

        when(studentFeeRepository.findOverdueFees(any())).thenReturn(List.of(overdueFee));
        when(studentFeeRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        int updated = feeService.applyLateFeesToOverdue();

        assertEquals(1, updated);
        assertEquals(StudentFee.FeeStatus.OVERDUE, overdueFee.getStatus());
        assertTrue(overdueFee.getLateFee().compareTo(BigDecimal.ZERO) > 0,
                "Late fee should be greater than zero");
    }
}
