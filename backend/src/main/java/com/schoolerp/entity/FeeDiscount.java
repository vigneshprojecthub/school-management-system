package com.schoolerp.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@JsonIgnoreProperties({"hibernateLazyInitializer","handler"})
@Entity @Table(name="fee_discounts")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class FeeDiscount {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    @JsonIgnore @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="fee_structure_id")
    private FeeStructure feeStructure;
    @JsonIgnore @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="student_id")
    private Student student;
    @Column(nullable=false) private String name;
    @Enumerated(EnumType.STRING) private DiscountType type;
    @Column(nullable=false, precision=10, scale=2) private BigDecimal value;
    @Column(name="valid_from") private LocalDate validFrom;
    @Column(name="valid_to")   private LocalDate validTo;
    public enum DiscountType { PERCENTAGE, FIXED }
}
