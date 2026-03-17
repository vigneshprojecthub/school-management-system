package com.schoolerp.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@JsonIgnoreProperties({"hibernateLazyInitializer","handler","authorities"})
@Entity @Table(name="users")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class User implements UserDetails {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    @Column(nullable=false, unique=true)
    private String email;
    @JsonIgnore @Column(name="password_hash")
    private String passwordHash;
    @Column(name="full_name", nullable=false)
    private String fullName;
    private String phone;
    @Column(name="avatar_url")
    private String avatarUrl;
    @Builder.Default @Column(name="is_active")
    private boolean active = true;
    @Column(name="oauth_provider") private String oauthProvider;
    @Column(name="oauth_id")       private String oauthId;
    @Column(name="created_at")     private LocalDateTime createdAt;
    @Column(name="updated_at")     private LocalDateTime updatedAt;
    @Builder.Default
    @ManyToMany(fetch=FetchType.EAGER)
    @JoinTable(name="user_roles",
        joinColumns=@JoinColumn(name="user_id"),
        inverseJoinColumns=@JoinColumn(name="role_id"))
    private Set<Role> roles = new HashSet<>();
    @PrePersist protected void onCreate() { createdAt = updatedAt = LocalDateTime.now(); }
    @PreUpdate  protected void onUpdate() { updatedAt = LocalDateTime.now(); }
    @JsonIgnore @Override public Collection<? extends GrantedAuthority> getAuthorities() {
        return roles.stream().map(r -> new SimpleGrantedAuthority("ROLE_"+r.getName())).collect(Collectors.toSet());
    }
    @JsonIgnore @Override public String  getPassword()             { return passwordHash; }
    @JsonIgnore @Override public String  getUsername()             { return email; }
    @JsonIgnore @Override public boolean isAccountNonExpired()     { return true; }
    @JsonIgnore @Override public boolean isAccountNonLocked()      { return true; }
    @JsonIgnore @Override public boolean isCredentialsNonExpired() { return true; }
    @JsonIgnore @Override public boolean isEnabled()               { return active; }
}
