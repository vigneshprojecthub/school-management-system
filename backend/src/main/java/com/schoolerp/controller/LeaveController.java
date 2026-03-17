package com.schoolerp.controller;

import com.schoolerp.dto.response.ApiResponse;
import com.schoolerp.entity.Leave;
import com.schoolerp.security.CurrentUser;
import com.schoolerp.security.JwtPrincipal;
import com.schoolerp.service.LeaveService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/leaves")
@RequiredArgsConstructor
@Tag(name = "Leave Management")
public class LeaveController {

    private final LeaveService leaveService;

    @PostMapping
    public ResponseEntity<ApiResponse<Leave>> apply(
            @RequestParam Leave.LeaveType leaveType,
            @RequestParam String fromDate,
            @RequestParam String toDate,
            @RequestParam(required = false) String reason,
            @CurrentUser JwtPrincipal principal) {
        return ResponseEntity.status(201).body(ApiResponse.ok(
                leaveService.apply(principal.getUserId(), leaveType,
                        LocalDate.parse(fromDate), LocalDate.parse(toDate), reason)));
    }

    @GetMapping("/my")
    public ResponseEntity<ApiResponse<List<Leave>>> myLeaves(@CurrentUser JwtPrincipal principal) {
        return ResponseEntity.ok(ApiResponse.ok(leaveService.getByUser(principal.getUserId())));
    }

    @GetMapping("/pending")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<List<Leave>>> pending() {
        return ResponseEntity.ok(ApiResponse.ok(leaveService.getPending()));
    }

    @PutMapping("/{id}/approve")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Leave>> approve(
            @PathVariable Long id, @CurrentUser JwtPrincipal principal) {
        return ResponseEntity.ok(ApiResponse.ok(
                leaveService.approve(id, principal.getUserId())));
    }

    @PutMapping("/{id}/reject")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Leave>> reject(
            @PathVariable Long id, @CurrentUser JwtPrincipal principal) {
        return ResponseEntity.ok(ApiResponse.ok(
                leaveService.reject(id, principal.getUserId())));
    }

    @GetMapping("/balance")
    public ResponseEntity<ApiResponse<Map<String, Integer>>> balance(
            @CurrentUser JwtPrincipal principal) {
        return ResponseEntity.ok(ApiResponse.ok(Map.of(
                "casual",   leaveService.getLeaveBalance(principal.getUserId(), Leave.LeaveType.CASUAL),
                "sick",     leaveService.getLeaveBalance(principal.getUserId(), Leave.LeaveType.SICK),
                "earned",   leaveService.getLeaveBalance(principal.getUserId(), Leave.LeaveType.EARNED)
        )));
    }
}
