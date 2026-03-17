package com.schoolerp.controller;

import com.schoolerp.dto.request.ExpenseRequest;
import com.schoolerp.dto.response.ApiResponse;
import com.schoolerp.entity.*;
import com.schoolerp.exception.EntityNotFoundException;
import com.schoolerp.repository.UserRepository;
import com.schoolerp.security.CurrentUser;
import com.schoolerp.security.JwtPrincipal;
import com.schoolerp.service.AccountsService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.Map;

@RestController
@RequestMapping("/api/accounts")
@RequiredArgsConstructor
@Tag(name = "Accounts")
public class AccountsController {

    private final AccountsService accountsService;
    private final UserRepository  userRepository;

    @PostMapping("/expenses")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Expense>> addExpense(
            @Valid @RequestBody ExpenseRequest req, @CurrentUser JwtPrincipal principal) {
        User user = userRepository.findById(principal.getUserId())
                .orElseThrow(() -> new EntityNotFoundException("User", principal.getUserId()));
        return ResponseEntity.status(201).body(ApiResponse.ok(accountsService.recordExpense(req, user)));
    }

    @PutMapping("/expenses/{id}/approve")
    @PreAuthorize("hasAnyRole('ADMIN','TRUST')")
    public ResponseEntity<ApiResponse<Expense>> approveExpense(
            @PathVariable Long id, @CurrentUser JwtPrincipal principal) {
        User user = userRepository.findById(principal.getUserId())
                .orElseThrow(() -> new EntityNotFoundException("User", principal.getUserId()));
        return ResponseEntity.ok(ApiResponse.ok(accountsService.approveExpense(id, user)));
    }

    @GetMapping("/report/daily")
    @PreAuthorize("hasAnyRole('ADMIN','TRUST')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> daily(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return ResponseEntity.ok(ApiResponse.ok(
                accountsService.getDailyReport(date != null ? date : LocalDate.now())));
    }

    @GetMapping("/report/monthly")
    @PreAuthorize("hasAnyRole('ADMIN','TRUST')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> monthly(
            @RequestParam int month, @RequestParam int year) {
        return ResponseEntity.ok(ApiResponse.ok(accountsService.getMonthlyReport(month, year)));
    }

    @GetMapping("/expenses/pending")
    @PreAuthorize("hasAnyRole('ADMIN','TRUST')")
    public ResponseEntity<ApiResponse<?>> pendingExpenses() {
        return ResponseEntity.ok(ApiResponse.ok(accountsService.getPendingApprovals()));
    }
}
