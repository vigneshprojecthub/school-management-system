package com.schoolerp.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@JsonIgnoreProperties({"hibernateLazyInitializer","handler"})
@Entity @Table(name="purchase_orders")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class PurchaseOrder {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    @Column(name="vendor_name", nullable=false) private String vendorName;
    @Column(name="vendor_contact") private String vendorContact;
    private String category;
    private String description;
    @Builder.Default private Integer quantity = 1;
    @Column(name="unit_price",    precision=10, scale=2) private BigDecimal unitPrice;
    @Column(name="total_amount",  precision=10, scale=2) private BigDecimal totalAmount;
    @Builder.Default @Enumerated(EnumType.STRING)
    private PurchaseStatus status = PurchaseStatus.PENDING;
    @Column(name="ordered_date")   private LocalDate orderedDate;
    @Column(name="received_date")  private LocalDate receivedDate;
    @JsonIgnore @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="created_by")
    private User createdBy;
    public enum PurchaseStatus { PENDING, APPROVED, ORDERED, RECEIVED, CANCELLED }
}
