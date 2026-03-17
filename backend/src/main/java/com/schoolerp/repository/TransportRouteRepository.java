package com.schoolerp.repository;

import com.schoolerp.entity.TransportRoute;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface TransportRouteRepository extends JpaRepository<TransportRoute, Long> {
    Optional<TransportRoute> findByRouteNumber(String number);
}
