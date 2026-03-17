package com.schoolerp.controller;

import com.schoolerp.dto.response.ApiResponse;
import com.schoolerp.entity.Staff;
import com.schoolerp.service.StaffService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/staff")
@RequiredArgsConstructor
@Tag(name = "Staff")
public class StaffController {

    private final StaffService staffService;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Staff>> create(
            @RequestParam String email,
            @RequestParam String fullName,
            @RequestParam(required = false) String phone,
            @RequestParam String employeeCode,
            @RequestParam Staff.Department department,
            @RequestParam(required = false) String designation,
            @RequestParam String joiningDate) {
        return ResponseEntity.status(201).body(ApiResponse.ok(
                staffService.create(email, fullName, phone, employeeCode,
                        department, designation, LocalDate.parse(joiningDate))));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','TRUST')")
    public ResponseEntity<ApiResponse<Page<Staff>>> list(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) Staff.Department department) {
        Pageable pageable = PageRequest.of(page, size);
        return ResponseEntity.ok(ApiResponse.ok(
                department != null
                        ? staffService.findByDepartment(department, pageable)
                        : staffService.findAll(pageable)));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','TRUST') or authentication.principal.userId == #id")
    public ResponseEntity<ApiResponse<Staff>> get(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(staffService.findById(id)));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Staff>> update(
            @PathVariable Long id,
            @RequestParam(required = false) String designation,
            @RequestParam(required = false) Staff.Department department) {
        return ResponseEntity.ok(ApiResponse.ok(staffService.update(id, designation, department)));
    }
}
