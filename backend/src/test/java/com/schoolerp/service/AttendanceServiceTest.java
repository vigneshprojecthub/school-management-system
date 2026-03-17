package com.schoolerp.service;

import com.schoolerp.dto.request.BulkAttendanceRequest;
import com.schoolerp.entity.*;
import com.schoolerp.repository.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AttendanceServiceTest {

    @Mock StudentAttendanceRepository attendanceRepository;
    @Mock StudentRepository           studentRepository;
    @Mock ClassEntityRepository       classEntityRepository;
    @Mock NotificationService         notificationService;
    @Mock ParentRepository            parentRepository;

    @InjectMocks AttendanceService attendanceService;

    private ClassEntity testClass;
    private Student     testStudent;
    private User        markedBy;

    @BeforeEach
    void setUp() {
        testClass = ClassEntity.builder().id(1L).name("10").section("A").build();
        User su = User.builder().id(10L).email("s@s.com").fullName("Test Student").build();
        testStudent = Student.builder().id(1L).user(su).classEntity(testClass).build();
        markedBy = User.builder().id(2L).email("t@t.com").fullName("Teacher").build();
    }

    @Test
    void bulkMark_marksAllUnmarkedStudents() {
        when(classEntityRepository.findById(1L)).thenReturn(Optional.of(testClass));
        when(attendanceRepository.findMarkedStudentIds(1L, LocalDate.now()))
                .thenReturn(List.of()); // none marked yet
        when(studentRepository.findById(1L)).thenReturn(Optional.of(testStudent));
        when(attendanceRepository.saveAll(anyList())).thenAnswer(inv -> inv.getArgument(0));

        var entry = new BulkAttendanceRequest.AttendanceEntry();
        entry.setStudentId(1L);
        entry.setStatus(StudentAttendance.AttendanceStatus.PRESENT);

        var req = new BulkAttendanceRequest();
        req.setClassId(1L);
        req.setDate(LocalDate.now());
        req.setEntries(List.of(entry));

        List<StudentAttendance> result = attendanceService.bulkMark(req, markedBy);

        assertEquals(1, result.size());
        assertEquals(StudentAttendance.AttendanceStatus.PRESENT, result.get(0).getStatus());
        verify(attendanceRepository).saveAll(anyList());
    }

    @Test
    void bulkMark_skipsAlreadyMarkedStudents() {
        when(classEntityRepository.findById(1L)).thenReturn(Optional.of(testClass));
        when(attendanceRepository.findMarkedStudentIds(1L, LocalDate.now()))
                .thenReturn(List.of(1L)); // student 1 already marked
        when(attendanceRepository.saveAll(anyList())).thenAnswer(inv -> inv.getArgument(0));

        var entry = new BulkAttendanceRequest.AttendanceEntry();
        entry.setStudentId(1L);
        entry.setStatus(StudentAttendance.AttendanceStatus.PRESENT);

        var req = new BulkAttendanceRequest();
        req.setClassId(1L);
        req.setDate(LocalDate.now());
        req.setEntries(List.of(entry));

        List<StudentAttendance> result = attendanceService.bulkMark(req, markedBy);
        assertEquals(0, result.size(), "Already-marked student should be skipped");
    }

    @Test
    void bulkMark_sendsAbsenceAlertsForAbsentStudents() {
        when(classEntityRepository.findById(1L)).thenReturn(Optional.of(testClass));
        when(attendanceRepository.findMarkedStudentIds(1L, LocalDate.now()))
                .thenReturn(List.of());
        when(studentRepository.findById(1L)).thenReturn(Optional.of(testStudent));
        when(attendanceRepository.saveAll(anyList())).thenAnswer(inv -> inv.getArgument(0));

        var entry = new BulkAttendanceRequest.AttendanceEntry();
        entry.setStudentId(1L);
        entry.setStatus(StudentAttendance.AttendanceStatus.ABSENT);

        var req = new BulkAttendanceRequest();
        req.setClassId(1L);
        req.setDate(LocalDate.now());
        req.setEntries(List.of(entry));

        attendanceService.bulkMark(req, markedBy);

        verify(notificationService).sendAbsenceAlerts(eq(List.of(1L)), any(LocalDate.class));
    }

    @Test
    void getStudentMonthlySummary_calculatesPercentageCorrectly() {
        LocalDate today = LocalDate.now();
        int month = today.getMonthValue();
        int year  = today.getYear();
        LocalDate from = LocalDate.of(year, month, 1);
        LocalDate to   = from.withDayOfMonth(from.lengthOfMonth());

        List<StudentAttendance> records = new ArrayList<>();
        // 20 present, 5 absent
        for (int i = 0; i < 20; i++) {
            records.add(StudentAttendance.builder()
                    .date(from.plusDays(i))
                    .status(StudentAttendance.AttendanceStatus.PRESENT).build());
        }
        for (int i = 20; i < 25; i++) {
            records.add(StudentAttendance.builder()
                    .date(from.plusDays(i))
                    .status(StudentAttendance.AttendanceStatus.ABSENT).build());
        }

        when(attendanceRepository.findByStudentIdAndDateBetween(1L, from, to))
                .thenReturn(records);

        Map<String, Object> summary = attendanceService.getStudentMonthlySummary(1L, month, year);

        assertEquals(20L, summary.get("present"));
        assertEquals(5L,  summary.get("absent"));
        assertEquals(80.0, (double) summary.get("percentage"), 0.1);
    }
}
