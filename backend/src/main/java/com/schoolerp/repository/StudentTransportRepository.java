package com.schoolerp.repository;

import com.schoolerp.entity.StudentTransport;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface StudentTransportRepository extends JpaRepository<StudentTransport, Long> {
    Optional<StudentTransport> findByStudentId(Long studentId);
    List<StudentTransport> findByBusId(Long busId);
    List<StudentTransport> findByRouteId(Long routeId);
}
