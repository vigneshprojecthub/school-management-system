package com.schoolerp.controller;

import com.schoolerp.dto.request.BulkAttendanceRequest;
import com.schoolerp.dto.response.ApiResponse;
import com.schoolerp.entity.*;
import com.schoolerp.exception.EntityNotFoundException;
import com.schoolerp.repository.UserRepository;
import com.schoolerp.security.CurrentUser;
import com.schoolerp.security.JwtPrincipal;
import com.schoolerp.service.AttendanceService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.util.*;

@RestController
@RequestMapping("/api/attendance")
@RequiredArgsConstructor
@Tag(name = "Attendance")
public class AttendanceController {

    private final AttendanceService attendanceService;
    private final UserRepository    userRepository;

    @PostMapping("/students/bulk")
    @PreAuthorize("hasAnyRole('TEACHER','ADMIN')")
    public ResponseEntity<ApiResponse<List<StudentAttendance>>> bulkMark(
            @Valid @RequestBody BulkAttendanceRequest req,
            @CurrentUser JwtPrincipal principal) {
        User user = userRepository.findById(principal.getUserId())
                .orElseThrow(() -> new EntityNotFoundException("User", principal.getUserId()));
        return ResponseEntity.ok(ApiResponse.ok(attendanceService.bulkMark(req, user)));
    }

    @GetMapping("/students/{studentId}")
    @PreAuthorize("hasAnyRole('ADMIN','TEACHER','TRUST') or @studentAccessChecker.canAccess(authentication, #studentId)")
    public ResponseEntity<ApiResponse<Map<String, Object>>> studentSummary(
            @PathVariable Long studentId,
            @RequestParam(defaultValue = "0") int month,
            @RequestParam(defaultValue = "0") int year) {
        LocalDate now = LocalDate.now();
        int m = month == 0 ? now.getMonthValue() : month;
        int y = year  == 0 ? now.getYear()        : year;
        return ResponseEntity.ok(ApiResponse.ok(
                attendanceService.getStudentMonthlySummary(studentId, m, y)));
    }

    @GetMapping("/class/{classId}/today")
    @PreAuthorize("hasAnyRole('TEACHER','ADMIN')")
    public ResponseEntity<ApiResponse<List<StudentAttendance>>> today(@PathVariable Long classId) {
        return ResponseEntity.ok(ApiResponse.ok(
                attendanceService.getClassAttendanceToday(classId)));
    }

    @GetMapping("/class/{classId}/sheet")
    @PreAuthorize("hasAnyRole('ADMIN','TEACHER','TRUST')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> sheet(
            @PathVariable Long classId,
            @RequestParam int month,
            @RequestParam int year) {
        return ResponseEntity.ok(ApiResponse.ok(
                attendanceService.getMonthlySheet(classId, month, year)));
    }

    @GetMapping("/absentees/today")
    @PreAuthorize("hasAnyRole('ADMIN','TRUST')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> absentToday() {
        return ResponseEntity.ok(ApiResponse.ok(attendanceService.getAbsentToday()));
    }
}
