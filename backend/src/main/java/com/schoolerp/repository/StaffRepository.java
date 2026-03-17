package com.schoolerp.repository;

import com.schoolerp.entity.Staff;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface StaffRepository extends JpaRepository<Staff, Long> {
    Optional<Staff> findByUserId(Long userId);
    Optional<Staff> findByEmployeeCode(String code);
    boolean existsByEmployeeCode(String code);
    Page<Staff> findByDepartment(Staff.Department department, Pageable pageable);
}
