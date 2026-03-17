package com.schoolerp.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@JsonIgnoreProperties({"hibernateLazyInitializer","handler"})
@Entity @Table(name="students")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Student {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    @OneToOne(fetch=FetchType.EAGER)
    @JoinColumn(name="user_id", nullable=false, unique=true)
    private User user;
    @Column(name="admission_number", nullable=false, unique=true) private String admissionNumber;
    @Column(name="date_of_birth",    nullable=false)              private LocalDate dateOfBirth;
    @Enumerated(EnumType.STRING) @Column(nullable=false)          private Gender gender;
    @Column(name="blood_group")   private String bloodGroup;
    private String address;
    private String city;
    private String state;
    private String pincode;
    @ManyToOne(fetch=FetchType.EAGER)
    @JoinColumn(name="class_id", nullable=false)
    private ClassEntity classEntity;
    @Column(name="roll_number")  private Integer rollNumber;
    @Builder.Default @Enumerated(EnumType.STRING)
    private StudentStatus status = StudentStatus.ACTIVE;
    @Column(name="admission_date", nullable=false) private LocalDate admissionDate;
    @Column(name="previous_school")               private String previousSchool;
    @Column(name="created_at")                    private LocalDateTime createdAt;
    @Column(name="updated_at")                    private LocalDateTime updatedAt;
    @PrePersist protected void onCreate() { createdAt = updatedAt = LocalDateTime.now(); }
    @PreUpdate  protected void onUpdate() { updatedAt = LocalDateTime.now(); }
    public enum Gender        { MALE, FEMALE, OTHER }
    public enum StudentStatus { ACTIVE, INACTIVE, TRANSFERRED }
}
