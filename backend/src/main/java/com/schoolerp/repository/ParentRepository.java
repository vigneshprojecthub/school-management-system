package com.schoolerp.repository;

import com.schoolerp.entity.Parent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ParentRepository extends JpaRepository<Parent, Long> {
    List<Parent> findByStudentId(Long studentId);
    Optional<Parent> findByUserId(Long userId);
    Optional<Parent> findByStudentIdAndPrimaryContact(Long studentId, boolean primary);
}
