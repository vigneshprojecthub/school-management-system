package com.schoolerp.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@JsonIgnoreProperties({"hibernateLazyInitializer","handler"})
@Entity @Table(name="leaves")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Leave {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch=FetchType.EAGER) @JoinColumn(name="user_id", nullable=false)
    private User user;
    @Enumerated(EnumType.STRING) @Column(name="leave_type", nullable=false)
    private LeaveType leaveType;
    @Column(name="from_date", nullable=false) private LocalDate fromDate;
    @Column(name="to_date",   nullable=false) private LocalDate toDate;
    @Builder.Default private int days = 1;
    private String reason;
    @Builder.Default @Enumerated(EnumType.STRING)
    private LeaveStatus status = LeaveStatus.PENDING;
    @JsonIgnore @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="approved_by")
    private User approvedBy;
    @Column(name="approved_at") private LocalDateTime approvedAt;
    public enum LeaveType   { SICK, CASUAL, EARNED, MATERNITY, PATERNITY }
    public enum LeaveStatus { PENDING, APPROVED, REJECTED }
}
