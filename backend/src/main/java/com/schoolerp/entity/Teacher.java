package com.schoolerp.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;

@JsonIgnoreProperties({"hibernateLazyInitializer","handler"})
@Entity @Table(name="teachers")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Teacher {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    @OneToOne(fetch=FetchType.EAGER)
    @JoinColumn(name="user_id", nullable=false, unique=true)
    private User user;
    @Column(name="employee_code", nullable=false, unique=true) private String employeeCode;
    private String department;
    private String designation;
    private String qualification;
    @Builder.Default @Column(name="experience_years") private int experienceYears = 0;
    @Column(name="joining_date", nullable=false)       private LocalDate joiningDate;
    @Builder.Default @Column(name="is_class_teacher")
    private boolean classTeacher = false;
    @JsonIgnore
    @ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="class_id")
    private ClassEntity classEntity;
}
