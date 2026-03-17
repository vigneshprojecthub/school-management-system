package com.schoolerp.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@JsonIgnoreProperties({"hibernateLazyInitializer","handler"})
@Entity @Table(name="student_fees")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class StudentFee {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch=FetchType.EAGER) @JoinColumn(name="student_id", nullable=false)
    private Student student;
    @ManyToOne(fetch=FetchType.EAGER) @JoinColumn(name="fee_structure_id", nullable=false)
    private FeeStructure feeStructure;
    @ManyToOne(fetch=FetchType.EAGER) @JoinColumn(name="academic_year_id", nullable=false)
    private AcademicYear academicYear;
    private Integer month;
    private Integer year;
    @Column(name="due_date") private LocalDate dueDate;
    @Column(name="total_amount", nullable=false, precision=10, scale=2) private BigDecimal totalAmount;
    @Builder.Default @Column(precision=10, scale=2) private BigDecimal discount = BigDecimal.ZERO;
    @Builder.Default @Column(name="late_fee", precision=10, scale=2) private BigDecimal lateFee = BigDecimal.ZERO;
    @Column(name="net_amount", nullable=false, precision=10, scale=2) private BigDecimal netAmount;
    @Builder.Default @Enumerated(EnumType.STRING) private FeeStatus status = FeeStatus.PENDING;
    @Column(name="paid_at") private LocalDateTime paidAt;
    @JsonIgnore @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="created_by")
    private User createdBy;
    public enum FeeStatus { PENDING, PAID, PARTIAL, OVERDUE, WAIVED }
}
