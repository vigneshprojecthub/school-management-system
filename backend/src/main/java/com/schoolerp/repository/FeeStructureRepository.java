package com.schoolerp.repository;

import com.schoolerp.entity.FeeStructure;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.*;

@Repository
public interface FeeStructureRepository extends JpaRepository<FeeStructure, Long> {
    Optional<FeeStructure> findByClassEntityIdAndAcademicYearId(Long classId, Long yearId);
    List<FeeStructure> findByAcademicYearId(Long yearId);
}
