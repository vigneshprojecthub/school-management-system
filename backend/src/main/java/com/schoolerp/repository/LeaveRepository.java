package com.schoolerp.repository;

import com.schoolerp.entity.Leave;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface LeaveRepository extends JpaRepository<Leave, Long> {
    List<Leave> findByUserId(Long userId);
    List<Leave> findByStatus(Leave.LeaveStatus status);
    List<Leave> findByUserIdAndStatus(Long userId, Leave.LeaveStatus status);
}
