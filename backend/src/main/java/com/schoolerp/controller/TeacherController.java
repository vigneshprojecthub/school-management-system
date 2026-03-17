package com.schoolerp.controller;

import com.schoolerp.dto.request.CreateTeacherRequest;
import com.schoolerp.dto.response.ApiResponse;
import com.schoolerp.entity.Teacher;
import com.schoolerp.service.TeacherService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/teachers")
@RequiredArgsConstructor
@Tag(name = "Teachers")
public class TeacherController {

    private final TeacherService teacherService;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Teacher>> create(
            @Valid @RequestBody CreateTeacherRequest req) {
        return ResponseEntity.status(201).body(ApiResponse.ok(teacherService.create(req)));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','TRUST')")
    public ResponseEntity<ApiResponse<Page<Teacher>>> list(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(ApiResponse.ok(
                teacherService.findAll(PageRequest.of(page, size))));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','TRUST') or @teacherAccessChecker.canAccess(authentication, #id)")
    public ResponseEntity<ApiResponse<Teacher>> get(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(teacherService.findById(id)));
    }

    @GetMapping("/{id}/dashboard")
    @PreAuthorize("hasRole('ADMIN') or @teacherAccessChecker.canAccess(authentication, #id)")
    public ResponseEntity<ApiResponse<Map<String, Object>>> dashboard(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(teacherService.getDashboard(id)));
    }
}
