package com.schoolerp.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;

@JsonIgnoreProperties({"hibernateLazyInitializer","handler"})
@Entity @Table(name="student_attendance",
    uniqueConstraints=@UniqueConstraint(columnNames={"student_id","date"}))
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class StudentAttendance {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch=FetchType.EAGER)
    @JoinColumn(name="student_id", nullable=false)
    private Student student;
    @JsonIgnore @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="class_id")
    private ClassEntity classEntity;
    @Column(nullable=false) private LocalDate date;
    private String period;
    @Enumerated(EnumType.STRING) @Column(nullable=false)
    private AttendanceStatus status;
    private String remarks;
    @JsonIgnore @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="marked_by")
    private User markedBy;
    public enum AttendanceStatus { PRESENT, ABSENT, LATE, HALF_DAY }
}
