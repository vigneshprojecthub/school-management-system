package com.schoolerp.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@JsonIgnoreProperties({"hibernateLazyInitializer","handler"})
@Entity @Table(name="refresh_tokens")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class RefreshToken {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    @Column(nullable=false, unique=true) private String token;
    @Builder.Default @Column(nullable=false) private boolean revoked = false;
    @Column(name="expires_at", nullable=false) private LocalDateTime expiresAt;
    @Column(name="created_at")                 private LocalDateTime createdAt;
    @JsonIgnore
    @ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="user_id", nullable=false)
    private User user;
    @PrePersist protected void onCreate() { createdAt = LocalDateTime.now(); }
    public boolean isExpired() { return LocalDateTime.now().isAfter(expiresAt); }
}
