package com.schoolerp.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@JsonIgnoreProperties({"hibernateLazyInitializer","handler"})
@Entity @Table(name="salary_payments")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class SalaryPayment {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch=FetchType.EAGER) @JoinColumn(name="user_id", nullable=false)
    private User user;
    @Column(nullable=false) private Integer month;
    @Column(nullable=false) private Integer year;
    @Column(name="gross_salary", nullable=false, precision=10, scale=2) private BigDecimal grossSalary;
    @Column(nullable=false, precision=10, scale=2) private BigDecimal deductions;
    @Column(name="net_salary", nullable=false, precision=10, scale=2)   private BigDecimal netSalary;
    @Column(name="payment_date") private LocalDate paymentDate;
    @Builder.Default @Enumerated(EnumType.STRING) @Column(name="payment_mode")
    private PaymentMode paymentMode = PaymentMode.BANK_TRANSFER;
    @Builder.Default @Enumerated(EnumType.STRING)
    private SalaryStatus status = SalaryStatus.PENDING;
    @Column(name="transaction_ref") private String transactionRef;
    public enum PaymentMode  { CASH, BANK_TRANSFER, CHEQUE }
    public enum SalaryStatus { PENDING, PAID, HOLD }
}
