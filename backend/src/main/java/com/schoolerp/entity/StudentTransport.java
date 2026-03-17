package com.schoolerp.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;

@JsonIgnoreProperties({"hibernateLazyInitializer","handler"})
@Entity @Table(name="student_transports")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class StudentTransport {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch=FetchType.EAGER) @JoinColumn(name="student_id", nullable=false)
    private Student student;
    @ManyToOne(fetch=FetchType.EAGER) @JoinColumn(name="bus_id", nullable=false)
    private Bus bus;
    @ManyToOne(fetch=FetchType.EAGER) @JoinColumn(name="route_id")
    private TransportRoute route;
    @Column(name="pickup_point")   private String pickupPoint;
    @Column(name="boarding_stop")  private String boardingStop;
    @Column(name="valid_from")     private LocalDate validFrom;
    @Column(name="valid_to")       private LocalDate validTo;
    @ManyToOne(fetch=FetchType.EAGER) @JoinColumn(name="academic_year_id")
    private AcademicYear academicYear;
}
