package com.schoolerp.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;

@JsonIgnoreProperties({"hibernateLazyInitializer","handler"})
@Entity @Table(name="teacher_subject_allocations")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class TeacherSubjectAllocation {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch=FetchType.EAGER) @JoinColumn(name="teacher_id")
    private Teacher teacher;
    @ManyToOne(fetch=FetchType.EAGER) @JoinColumn(name="subject_id")
    private Subject subject;
    @ManyToOne(fetch=FetchType.EAGER) @JoinColumn(name="class_id")
    private ClassEntity classEntity;
    @ManyToOne(fetch=FetchType.EAGER) @JoinColumn(name="academic_year_id")
    private AcademicYear academicYear;
}
