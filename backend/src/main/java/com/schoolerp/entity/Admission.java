package com.schoolerp.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@JsonIgnoreProperties({"hibernateLazyInitializer","handler"})
@Entity @Table(name="admissions")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Admission {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    @Column(name="inquiry_date",    nullable=false) private LocalDate inquiryDate;
    @Column(name="applicant_name",  nullable=false) private String applicantName;
    @Column(name="dob")                             private LocalDate dob;
    @Enumerated(EnumType.STRING)                    private Student.Gender gender;
    @Column(name="class_applying_for")              private String classApplyingFor;
    @Column(name="parent_name")                     private String parentName;
    @Column(name="parent_phone")                    private String parentPhone;
    @Column(name="parent_email")                    private String parentEmail;
    @Column(columnDefinition="TEXT")                private String address;
    @Column(name="previous_school")                 private String previousSchool;
    @Builder.Default @Enumerated(EnumType.STRING)
    private AdmissionStatus status = AdmissionStatus.INQUIRY;
    @Column(columnDefinition="TEXT")                private String remarks;
    @JsonIgnore
    @ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="approved_by")                 private User approvedBy;
    @Column(name="approved_at")                     private LocalDateTime approvedAt;
    @Column(name="created_at")                      private LocalDateTime createdAt;
    @PrePersist protected void onCreate() { createdAt = LocalDateTime.now(); }
    public enum AdmissionStatus { INQUIRY, APPLIED, UNDER_REVIEW, APPROVED, REJECTED }
}
