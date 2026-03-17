package com.schoolerp.controller;

import com.schoolerp.dto.request.*;
import com.schoolerp.dto.response.ApiResponse;
import com.schoolerp.entity.*;
import com.schoolerp.exception.EntityNotFoundException;
import com.schoolerp.repository.UserRepository;
import com.schoolerp.security.CurrentUser;
import com.schoolerp.security.JwtPrincipal;
import com.schoolerp.service.*;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/api/fees")
@RequiredArgsConstructor
@Tag(name = "Fees")
public class FeeController {

    private final FeeService      feeService;
    private final RazorpayService razorpayService;
    private final UserRepository  userRepository;

    @PostMapping("/generate/class/{classId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> generate(
            @PathVariable Long classId,
            @RequestParam(required = false) Integer month,
            @RequestParam int year,
            @CurrentUser JwtPrincipal principal) {
        User user = userRepository.findById(principal.getUserId())
                .orElseThrow(() -> new EntityNotFoundException("User", principal.getUserId()));
        GenerateFeesRequest req = new GenerateFeesRequest();
        req.setClassId(classId);
        req.setMonth(month);
        req.setYear(year);
        return ResponseEntity.ok(ApiResponse.ok(feeService.generateFeesForClass(req, user)));
    }

    @GetMapping("/student/{studentId}")
    @PreAuthorize("hasAnyRole('ADMIN','TRUST') or @studentAccessChecker.canAccessByUser(authentication, #studentId)")
    public ResponseEntity<ApiResponse<List<StudentFee>>> studentFees(
            @PathVariable Long studentId) {
        return ResponseEntity.ok(ApiResponse.ok(feeService.getStudentFees(studentId)));
    }

    @GetMapping("/student/{studentId}/statement")
    @PreAuthorize("hasAnyRole('ADMIN','TRUST') or @studentAccessChecker.canAccessByUser(authentication, #studentId)")
    public ResponseEntity<ApiResponse<Map<String, Object>>> statement(
            @PathVariable Long studentId,
            @RequestParam Long academicYearId) {
        return ResponseEntity.ok(ApiResponse.ok(
                feeService.getStudentStatement(studentId, academicYearId)));
    }

    @PutMapping("/{id}/waive")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<StudentFee>> waive(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(feeService.waive(id)));
    }

    @PostMapping("/{id}/cash-payment")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<FeePayment>> cashPayment(
            @PathVariable Long id,
            @Valid @RequestBody CashPaymentRequest req,
            @CurrentUser JwtPrincipal principal) {
        User user = userRepository.findById(principal.getUserId())
                .orElseThrow(() -> new EntityNotFoundException("User", principal.getUserId()));
        return ResponseEntity.ok(ApiResponse.ok(
                razorpayService.recordCashPayment(id, req.getAmount(), user)));
    }
}
