package com.schoolerp.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import java.time.LocalTime;

@JsonIgnoreProperties({"hibernateLazyInitializer","handler"})
@Entity @Table(name="staff_attendance")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class StaffAttendance {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch=FetchType.EAGER) @JoinColumn(name="user_id", nullable=false)
    private User user;
    @Column(nullable=false) private LocalDate date;
    @Enumerated(EnumType.STRING)
    private StudentAttendance.AttendanceStatus status;
    @Column(name="check_in_time")  private LocalTime checkInTime;
    @Column(name="check_out_time") private LocalTime checkOutTime;
    @Builder.Default @Column(name="auto_late") private boolean autoLate = false;
    @JsonIgnore @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="marked_by")
    private User markedBy;
}
