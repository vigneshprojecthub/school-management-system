package com.schoolerp.controller;

import com.schoolerp.dto.request.AiChatRequest;
import com.schoolerp.dto.response.ApiResponse;
import com.schoolerp.service.AiService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.concurrent.CompletableFuture;

@RestController
@RequestMapping("/api/ai")
@RequiredArgsConstructor
@Tag(name = "AI Analytics")
public class AiController {

    private final AiService aiService;

    @PostMapping("/admin-chat")
    @PreAuthorize("hasAnyRole('ADMIN','TRUST')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> chat(
            @Valid @RequestBody AiChatRequest req) {
        return ResponseEntity.ok(ApiResponse.ok(aiService.adminChat(req.getQuestion())));
    }

    @PostMapping("/student-analytics/{studentId}")
    @PreAuthorize("hasAnyRole('ADMIN','TEACHER')")
    public CompletableFuture<ResponseEntity<ApiResponse<Map<String, Object>>>> studentAnalytics(
            @PathVariable Long studentId) {
        return aiService.analyzeStudent(studentId)
                .thenApply(result -> ResponseEntity.ok(ApiResponse.ok(result)));
    }

    @PostMapping("/fee-analytics")
    @PreAuthorize("hasAnyRole('ADMIN','TRUST')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> feeAnalytics(
            @RequestParam Long classId, @RequestParam int month, @RequestParam int year) {
        return ResponseEntity.ok(ApiResponse.ok(
                aiService.analyzeFeeCollection(classId, month, year)));
    }
}
