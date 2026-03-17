package com.schoolerp.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@JsonIgnoreProperties({"hibernateLazyInitializer","handler"})
@Entity @Table(name="salary_structures")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class SalaryStructure {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    @JsonIgnore @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="user_id", nullable=false)
    private User user;
    @Column(nullable=false, precision=10, scale=2) private BigDecimal basic;
    @Builder.Default @Column(precision=10, scale=2) private BigDecimal hra = BigDecimal.ZERO;
    @Builder.Default @Column(precision=10, scale=2) private BigDecimal da  = BigDecimal.ZERO;
    @Builder.Default @Column(name="other_allowances", precision=10, scale=2)
    private BigDecimal otherAllowances = BigDecimal.ZERO;
    @Builder.Default @Column(name="pf_deduction", precision=10, scale=2)
    private BigDecimal pfDeduction = BigDecimal.ZERO;
    @Builder.Default @Column(name="tax_deduction", precision=10, scale=2)
    private BigDecimal taxDeduction = BigDecimal.ZERO;
    @Column(name="effective_from", nullable=false) private LocalDate effectiveFrom;
}
