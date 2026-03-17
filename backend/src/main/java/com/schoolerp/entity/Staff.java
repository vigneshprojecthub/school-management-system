package com.schoolerp.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;

@JsonIgnoreProperties({"hibernateLazyInitializer","handler"})
@Entity @Table(name="staff")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Staff {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    @OneToOne(fetch=FetchType.EAGER)
    @JoinColumn(name="user_id", nullable=false, unique=true)
    private User user;
    @Column(name="employee_code", nullable=false, unique=true) private String employeeCode;
    @Enumerated(EnumType.STRING) private Department department;
    private String designation;
    private String qualification;
    @Column(name="joining_date", nullable=false) private LocalDate joiningDate;
    public enum Department { ADMIN, ACCOUNTS, LIBRARY, LAB, TRANSPORT, SECURITY, HOUSEKEEPING, OTHER }
}
