package com.schoolerp.repository;

import com.schoolerp.entity.Student;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface StudentRepository extends JpaRepository<Student, Long> {

    Optional<Student> findByAdmissionNumber(String admissionNumber);

    Optional<Student> findByUserId(Long userId);

    List<Student> findByClassEntityIdAndStatus(Long classId, Student.StudentStatus status);

    Page<Student> findByClassEntityId(Long classId, Pageable pageable);

    @Query("SELECT s FROM Student s JOIN s.user u WHERE " +
           "(:name IS NULL OR LOWER(u.fullName) LIKE LOWER(CONCAT('%',:name,'%'))) AND " +
           "(:classId IS NULL OR s.classEntity.id = :classId) AND " +
           "(:status IS NULL OR s.status = :status)")
    Page<Student> search(@Param("name") String name,
                         @Param("classId") Long classId,
                         @Param("status") Student.StudentStatus status,
                         Pageable pageable);

    @Query("SELECT COUNT(s) FROM Student s WHERE s.status = 'ACTIVE'")
    long countAllActive();

    @Query("SELECT COUNT(s) FROM Student s WHERE s.classEntity.id = :classId AND s.status = 'ACTIVE'")
    long countActiveByClass(@Param("classId") Long classId);
}
