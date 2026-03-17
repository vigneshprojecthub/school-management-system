package com.schoolerp.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@JsonIgnoreProperties({"hibernateLazyInitializer","handler"})
@Entity @Table(name="fee_structures")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class FeeStructure {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    @Column(nullable=false) private String name;
    @ManyToOne(fetch=FetchType.EAGER) @JoinColumn(name="class_id", nullable=false)
    private ClassEntity classEntity;
    @ManyToOne(fetch=FetchType.EAGER) @JoinColumn(name="academic_year_id", nullable=false)
    private AcademicYear academicYear;
    @Enumerated(EnumType.STRING) @Column(nullable=false)
    private Frequency frequency;
    @Builder.Default
    @OneToMany(mappedBy="feeStructure", cascade=CascadeType.ALL, fetch=FetchType.EAGER)
    private List<FeeComponent> components = new ArrayList<>();
    @Column(name="created_at") private LocalDateTime createdAt;
    @JsonIgnore @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="created_by")
    private User createdBy;
    @PrePersist protected void onCreate() { createdAt = LocalDateTime.now(); }
    public enum Frequency { MONTHLY, QUARTERLY, SEMI_ANNUAL, ANNUAL }
}
