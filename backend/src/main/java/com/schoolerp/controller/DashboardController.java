package com.schoolerp.controller;

import com.schoolerp.dto.response.ApiResponse;
import com.schoolerp.security.CurrentUser;
import com.schoolerp.security.JwtPrincipal;
import com.schoolerp.service.DashboardService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
@Tag(name = "Dashboards")
public class DashboardController {

    private final DashboardService dashboardService;

    @GetMapping("/admin")
    @PreAuthorize("hasAnyRole('ADMIN','TRUST')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> admin() {
        return ResponseEntity.ok(ApiResponse.ok(dashboardService.getAdminDashboard()));
    }

    @GetMapping("/trust")
    @PreAuthorize("hasRole('TRUST')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> trust() {
        return ResponseEntity.ok(ApiResponse.ok(dashboardService.getTrustDashboard()));
    }

    @GetMapping("/student/{studentId}")
    @PreAuthorize("hasAnyRole('ADMIN','TRUST') or @studentAccessChecker.canAccess(authentication, #studentId)")
    public ResponseEntity<ApiResponse<Map<String, Object>>> student(@PathVariable Long studentId) {
        return ResponseEntity.ok(ApiResponse.ok(dashboardService.getStudentDashboard(studentId)));
    }

    @GetMapping("/parent")
    @PreAuthorize("hasRole('PARENT')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> parent(
            @CurrentUser JwtPrincipal principal) {
        return ResponseEntity.ok(ApiResponse.ok(
                dashboardService.getParentDashboard(principal.getUserId())));
    }
}
