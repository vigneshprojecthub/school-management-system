package com.schoolerp.dto.request;
import com.schoolerp.entity.Notification;
import jakarta.validation.constraints.*;
import lombok.Data;
@Data public class SendNotificationRequest {
    @NotBlank private String title;
    @NotBlank private String body;
    @NotNull private Notification.NotificationType type;
    private String targetRole;
    private Long targetUserId;
    private Notification.Priority priority = Notification.Priority.NORMAL;
}
