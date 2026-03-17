package com.schoolerp.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@JsonIgnoreProperties({"hibernateLazyInitializer","handler"})
@Entity @Table(name="expenses")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Expense {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch=FetchType.EAGER) @JoinColumn(name="category_id", nullable=false)
    private ExpenseCategory category;
    @Column(nullable=false, precision=10, scale=2) private BigDecimal amount;
    private String description;
    @Column(nullable=false) private LocalDate date;
    private String vendor;
    @Column(name="bill_number") private String billNumber;
    @Builder.Default @Enumerated(EnumType.STRING) private ExpenseStatus status = ExpenseStatus.PENDING;
    @JsonIgnore @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="created_by")
    private User createdBy;
    @JsonIgnore @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="approved_by")
    private User approvedBy;
    public enum ExpenseStatus { PENDING, APPROVED, REJECTED }
}
