package com.schoolerp.controller;

import com.schoolerp.dto.request.SalaryStructureRequest;
import com.schoolerp.dto.response.ApiResponse;
import com.schoolerp.entity.*;
import com.schoolerp.security.CurrentUser;
import com.schoolerp.security.JwtPrincipal;
import com.schoolerp.service.SalaryService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/salary")
@RequiredArgsConstructor
@Tag(name = "Salary")
public class SalaryController {

    private final SalaryService salaryService;

    @PostMapping("/structure/{userId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<SalaryStructure>> setStructure(
            @PathVariable Long userId, @Valid @RequestBody SalaryStructureRequest req) {
        return ResponseEntity.ok(ApiResponse.ok(salaryService.setStructure(userId, req)));
    }

    @PostMapping("/generate")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> generate(
            @RequestParam int month, @RequestParam int year) {
        return ResponseEntity.ok(ApiResponse.ok(salaryService.generateMonthly(month, year)));
    }

    @GetMapping("/slip/{userId}")
    @PreAuthorize("hasRole('ADMIN') or authentication.principal.userId == #userId")
    public ResponseEntity<ApiResponse<Optional<SalaryPayment>>> slip(
            @PathVariable Long userId, @RequestParam int month, @RequestParam int year) {
        return ResponseEntity.ok(ApiResponse.ok(salaryService.getSlip(userId, month, year)));
    }

    @PutMapping("/{id}/pay")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<SalaryPayment>> pay(
            @PathVariable Long id,
            @RequestParam String mode,
            @RequestParam(required = false) String ref) {
        return ResponseEntity.ok(ApiResponse.ok(salaryService.processPayment(id, mode, ref)));
    }

    @GetMapping("/register")
    @PreAuthorize("hasAnyRole('ADMIN','TRUST')")
    public ResponseEntity<ApiResponse<?>> register(
            @RequestParam int month, @RequestParam int year) {
        return ResponseEntity.ok(ApiResponse.ok(salaryService.getMonthlyRegister(month, year)));
    }
}
