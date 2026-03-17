package com.schoolerp.controller;

import com.schoolerp.dto.request.FeeStructureRequest;
import com.schoolerp.dto.response.ApiResponse;
import com.schoolerp.entity.*;
import com.schoolerp.exception.EntityNotFoundException;
import com.schoolerp.repository.UserRepository;
import com.schoolerp.security.CurrentUser;
import com.schoolerp.security.JwtPrincipal;
import com.schoolerp.service.FeeService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/fee-structures")
@RequiredArgsConstructor
@Tag(name = "Fee Structures")
public class FeeStructureController {

    private final FeeService     feeService;
    private final UserRepository userRepository;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<FeeStructure>> create(
            @Valid @RequestBody FeeStructureRequest req,
            @CurrentUser JwtPrincipal principal) {
        User user = userRepository.findById(principal.getUserId())
                .orElseThrow(() -> new EntityNotFoundException("User", principal.getUserId()));
        return ResponseEntity.status(201).body(ApiResponse.ok(feeService.createStructure(req, user)));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','TRUST')")
    public ResponseEntity<ApiResponse<List<FeeStructure>>> list() {
        return ResponseEntity.ok(ApiResponse.ok(feeService.getAllStructures()));
    }

    @GetMapping("/class/{classId}")
    @PreAuthorize("hasAnyRole('ADMIN','TEACHER','TRUST')")
    public ResponseEntity<ApiResponse<FeeStructure>> forClass(@PathVariable Long classId) {
        return ResponseEntity.ok(ApiResponse.ok(feeService.getStructureForClass(classId)));
    }
}
