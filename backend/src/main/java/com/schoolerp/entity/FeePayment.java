package com.schoolerp.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@JsonIgnoreProperties({"hibernateLazyInitializer","handler"})
@Entity @Table(name="fee_payments")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class FeePayment {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    @JsonIgnore @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="student_fee_id")
    private StudentFee studentFee;
    @ManyToOne(fetch=FetchType.EAGER) @JoinColumn(name="student_id", nullable=false)
    private Student student;
    @Column(name="amount_paid", nullable=false, precision=10, scale=2)
    private BigDecimal amountPaid;
    @Builder.Default @Enumerated(EnumType.STRING) @Column(name="payment_mode")
    private PaymentMode paymentMode = PaymentMode.CASH;
    @Column(name="transaction_id")       private String transactionId;
    @Column(name="razorpay_order_id")    private String razorpayOrderId;
    @Column(name="razorpay_payment_id")  private String razorpayPaymentId;
    @Column(name="razorpay_signature")   private String razorpaySignature;
    @Builder.Default @Enumerated(EnumType.STRING)
    private PaymentStatus status = PaymentStatus.SUCCESS;
    @Column(name="payment_date")  private LocalDateTime paymentDate;
    @Column(name="paid_at")       private LocalDateTime paidAt;
    @Column(name="receipt_number") private String receiptNumber;
    @JsonIgnore @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="collected_by")
    private User collectedBy;
    @JsonIgnore @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="created_by")
    private User createdBy;
    @PrePersist protected void onCreate() { if (paidAt==null) paidAt = LocalDateTime.now(); }
    public enum PaymentMode   { CASH, ONLINE, CHEQUE, BANK_TRANSFER }
    public enum PaymentStatus { SUCCESS, FAILED, PENDING, REFUNDED }
}
