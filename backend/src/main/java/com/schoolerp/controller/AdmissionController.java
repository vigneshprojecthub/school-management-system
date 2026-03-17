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
import org.springframework.data.domain.*;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admissions")
@RequiredArgsConstructor
@Tag(name = "Admissions")
public class AdmissionController {

    private final AdmissionService admissionService;
    private final UserRepository   userRepository;

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','TRUST')")
    public ResponseEntity<ApiResponse<Admission>> create(@Valid @RequestBody AdmissionRequest req) {
        return ResponseEntity.status(201).body(ApiResponse.ok(admissionService.createInquiry(req)));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','TRUST')")
    public ResponseEntity<ApiResponse<Page<Admission>>> list(
            @RequestParam(required = false) Admission.AdmissionStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<Admission> result = status != null
                ? admissionService.getByStatus(status, pageable)
                : admissionService.getAll(pageable);
        return ResponseEntity.ok(ApiResponse.ok(result));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','TRUST')")
    public ResponseEntity<ApiResponse<Admission>> get(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(admissionService.findById(id)));
    }

    @PutMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Admission>> updateStatus(
            @PathVariable Long id,
            @Valid @RequestBody AdmissionStatusRequest req,
            @CurrentUser JwtPrincipal principal) {
        User user = userRepository.findById(principal.getUserId())
                .orElseThrow(() -> new EntityNotFoundException("User", principal.getUserId()));
        return ResponseEntity.ok(ApiResponse.ok(admissionService.updateStatus(id, req, user)));
    }

    @PostMapping("/{id}/approve")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Student>> approve(
            @PathVariable Long id,
            @Valid @RequestBody CreateStudentRequest req,
            @CurrentUser JwtPrincipal principal) {
        User user = userRepository.findById(principal.getUserId())
                .orElseThrow(() -> new EntityNotFoundException("User", principal.getUserId()));
        return ResponseEntity.ok(ApiResponse.ok("Student created successfully",
                admissionService.approveAndCreateStudent(id, req, user)));
    }
}
