package com.schoolerp.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;

@JsonIgnoreProperties({"hibernateLazyInitializer","handler"})
@Entity @Table(name="classes",
    uniqueConstraints=@UniqueConstraint(columnNames={"name","section","academic_year_id"}))
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ClassEntity {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    @Column(nullable=false, length=20) private String name;
    @Column(nullable=false, length=5)  private String section;
    @ManyToOne(fetch=FetchType.EAGER)
    @JoinColumn(name="academic_year_id", nullable=false)
    private AcademicYear academicYear;
    @JsonIgnore
    @ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="class_teacher_id")
    private User classTeacher;
    public String getFullName() { return name + " - " + section; }
}
