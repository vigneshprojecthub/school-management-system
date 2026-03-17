package com.schoolerp.repository;

import com.schoolerp.entity.Teacher;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.*;

@Repository
public interface TeacherRepository extends JpaRepository<Teacher, Long> {
    Optional<Teacher> findByUserId(Long userId);
    Optional<Teacher> findByEmployeeCode(String code);
    boolean existsByEmployeeCode(String code);

    @Query("SELECT COUNT(t) FROM Teacher t")
    long countAll();
}
