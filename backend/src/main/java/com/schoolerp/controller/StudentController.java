package com.schoolerp.controller;

import com.schoolerp.dto.request.*;
import com.schoolerp.dto.response.ApiResponse;
import com.schoolerp.entity.*;
import com.schoolerp.service.StudentService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;

@RestController
@RequestMapping("/api/students")
@RequiredArgsConstructor
@Tag(name = "Students")
public class StudentController {

    private final StudentService studentService;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','TRUST','TEACHER')")
    public ResponseEntity<ApiResponse<Page<Student>>> list(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Long classId,
            @RequestParam(required = false) Student.StudentStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(ApiResponse.ok(
                studentService.search(name, classId, status, PageRequest.of(page, size))));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','TEACHER','TRUST') or @studentAccessChecker.canAccess(authentication, #id)")
    public ResponseEntity<ApiResponse<Student>> get(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(studentService.findById(id)));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Student>> update(
            @PathVariable Long id, @Valid @RequestBody UpdateStudentRequest req) {
        return ResponseEntity.ok(ApiResponse.ok(studentService.update(id, req)));
    }

    @GetMapping("/{id}/dashboard")
    @PreAuthorize("hasAnyRole('ADMIN','TEACHER','TRUST') or @studentAccessChecker.canAccess(authentication, #id)")
    public ResponseEntity<ApiResponse<Map<String, Object>>> dashboard(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.ok(studentService.getDashboardData(id)));
    }

    @PostMapping("/{id}/documents")
    @PreAuthorize("hasAnyRole('ADMIN','STUDENT')")
    public ResponseEntity<ApiResponse<Map<String, String>>> uploadDoc(
            @PathVariable Long id,
            @RequestParam("file") MultipartFile file,
            @RequestParam String documentType) throws IOException {
        return ResponseEntity.ok(ApiResponse.ok(
                studentService.uploadDocument(id, file, documentType)));
    }
}
