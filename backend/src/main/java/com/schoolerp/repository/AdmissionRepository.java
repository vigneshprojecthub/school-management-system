package com.schoolerp.repository;

import com.schoolerp.entity.Admission;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;

@Repository
public interface AdmissionRepository extends JpaRepository<Admission, Long> {
    Page<Admission> findByStatus(Admission.AdmissionStatus status, Pageable pageable);
    long countByStatusAndCreatedAtBetween(
            Admission.AdmissionStatus status, LocalDateTime from, LocalDateTime to);
    Page<Admission> findByApplicantNameContainingIgnoreCase(String name, Pageable pageable);
}
