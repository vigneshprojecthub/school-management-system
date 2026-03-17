package com.schoolerp.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@JsonIgnoreProperties({"hibernateLazyInitializer","handler"})
@Entity @Table(name="notifications")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Notification {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    @Column(nullable=false) private String title;
    @Column(nullable=false, columnDefinition="TEXT") private String body;
    @Enumerated(EnumType.STRING) @Column(nullable=false)
    private NotificationType type;
    @Column(name="target_role") private String targetRole;
    @JsonIgnore @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="target_user_id")
    private User targetUser;
    @Builder.Default @Column(name="is_read") private boolean read = false;
    @Column(name="sent_at") private LocalDateTime sentAt;
    @JsonIgnore @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="created_by")
    private User createdBy;
    @Builder.Default @Enumerated(EnumType.STRING) @Column(name="priority")
    private Priority priority = Priority.NORMAL;
    @PrePersist protected void onCreate() { sentAt = LocalDateTime.now(); }
    public enum NotificationType { FEE_REMINDER, ABSENCE_ALERT, ANNOUNCEMENT, EXAM_REMINDER, GENERAL }
    public enum Priority { LOW, NORMAL, HIGH }
}
