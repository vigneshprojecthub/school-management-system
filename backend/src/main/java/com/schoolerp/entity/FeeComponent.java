package com.schoolerp.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;

@JsonIgnoreProperties({"hibernateLazyInitializer","handler"})
@Entity @Table(name="fee_components")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class FeeComponent {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    @JsonIgnore @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="fee_structure_id", nullable=false)
    private FeeStructure feeStructure;
    @Enumerated(EnumType.STRING) @Column(name="component_name", nullable=false)
    private ComponentName componentName;
    @Column(nullable=false, precision=10, scale=2) private BigDecimal amount;
    @Builder.Default @Column(name="is_optional") private boolean optional = false;
    public enum ComponentName { TUITION, TRANSPORT, LAB, LIBRARY, SPORTS, EXAM, OTHER }
}
