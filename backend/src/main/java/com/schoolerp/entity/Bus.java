package com.schoolerp.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.*;

@JsonIgnoreProperties({"hibernateLazyInitializer","handler"})
@Entity @Table(name="buses")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Bus {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    @Column(name="registration_number", nullable=false, unique=true) private String registrationNumber;
    @Builder.Default private Integer capacity = 40;
    @ManyToOne(fetch=FetchType.EAGER) @JoinColumn(name="route_id")
    private TransportRoute route;
    @JsonIgnore @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="driver_id")
    private User driver;
    @Builder.Default @Column(name="is_active") private boolean active = true;
}
