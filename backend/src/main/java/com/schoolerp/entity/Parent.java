package com.schoolerp.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;

@JsonIgnoreProperties({"hibernateLazyInitializer","handler"})
@Entity @Table(name="parents")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Parent {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    @JsonIgnore
    @ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="student_id", nullable=false)
    private Student student;
    @OneToOne(fetch=FetchType.EAGER)
    @JoinColumn(name="user_id", nullable=false, unique=true)
    private User user;
    @Enumerated(EnumType.STRING) private Relation relation;
    private String occupation;
    @Column(name="annual_income", precision=12, scale=2) private BigDecimal annualIncome;
    @Builder.Default @Column(name="is_primary_contact")
    private boolean primaryContact = false;
    public enum Relation { FATHER, MOTHER, GUARDIAN }
}
