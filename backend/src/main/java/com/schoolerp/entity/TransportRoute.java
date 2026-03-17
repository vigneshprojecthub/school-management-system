package com.schoolerp.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;

@JsonIgnoreProperties({"hibernateLazyInitializer","handler"})
@Entity @Table(name="transport_routes")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class TransportRoute {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    @Column(name="route_name",   nullable=false) private String routeName;
    @Column(name="route_number", nullable=false, unique=true) private String routeNumber;
    @Column(name="start_point")  private String startPoint;
    @Column(name="end_point")    private String endPoint;
    @Column(name="distance_km")  private Double distanceKm;
}
