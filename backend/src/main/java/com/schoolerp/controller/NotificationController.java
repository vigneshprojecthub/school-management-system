package com.schoolerp.controller;

import com.schoolerp.dto.request.SendNotificationRequest;
import com.schoolerp.dto.response.ApiResponse;
import com.schoolerp.entity.*;
import com.schoolerp.exception.EntityNotFoundException;
import com.schoolerp.repository.UserRepository;
import com.schoolerp.security.CurrentUser;
import com.schoolerp.security.JwtPrincipal;
import com.schoolerp.service.NotificationService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
@Tag(name = "Notifications")
public class NotificationController {

    private final NotificationService notificationService;
    private final UserRepository      userRepository;

    @PostMapping("/send")
    @PreAuthorize("hasAnyRole('ADMIN','TRUST')")
    public ResponseEntity<ApiResponse<Notification>> send(
            @Valid @RequestBody SendNotificationRequest req,
            @CurrentUser JwtPrincipal principal) {
        User creator = userRepository.findById(principal.getUserId())
                .orElseThrow(() -> new EntityNotFoundException("User", principal.getUserId()));
        return ResponseEntity.ok(ApiResponse.ok(
                notificationService.sendToUser(req.getTargetUserId(), req.getTitle(),
                        req.getBody(), req.getType(), creator)));
    }

    @PostMapping("/broadcast")
    @PreAuthorize("hasAnyRole('ADMIN','TRUST')")
    public ResponseEntity<ApiResponse<Void>> broadcast(
            @Valid @RequestBody SendNotificationRequest req,
            @CurrentUser JwtPrincipal principal) {
        User creator = userRepository.findById(principal.getUserId())
                .orElseThrow(() -> new EntityNotFoundException("User", principal.getUserId()));
        notificationService.broadcast(req.getTitle(), req.getBody(), creator);
        return ResponseEntity.ok(ApiResponse.ok("Broadcast sent", null));
    }

    @GetMapping("/my")
    public ResponseEntity<ApiResponse<Page<Notification>>> myNotifications(
            @CurrentUser JwtPrincipal principal,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(ApiResponse.ok(
                notificationService.getUserNotifications(principal.getUserId(),
                        PageRequest.of(page, size))));
    }

    @PutMapping("/{id}/read")
    public ResponseEntity<ApiResponse<Void>> markRead(
            @PathVariable Long id, @CurrentUser JwtPrincipal principal) {
        notificationService.markRead(id, principal.getUserId());
        return ResponseEntity.ok(ApiResponse.ok("Marked as read", null));
    }

    @GetMapping("/unread-count")
    public ResponseEntity<ApiResponse<Long>> unreadCount(@CurrentUser JwtPrincipal principal) {
        return ResponseEntity.ok(ApiResponse.ok(
                notificationService.getUnreadCount(principal.getUserId())));
    }
}
