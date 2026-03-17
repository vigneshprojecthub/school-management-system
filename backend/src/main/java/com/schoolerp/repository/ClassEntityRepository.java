package com.schoolerp.repository;

import com.schoolerp.entity.ClassEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.*;

@Repository
public interface ClassEntityRepository extends JpaRepository<ClassEntity, Long> {
    List<ClassEntity> findByAcademicYearId(Long academicYearId);
    Optional<ClassEntity> findByNameAndSectionAndAcademicYearId(String name, String section, Long yearId);
}
