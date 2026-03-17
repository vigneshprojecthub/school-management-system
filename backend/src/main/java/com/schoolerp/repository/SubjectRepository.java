package com.schoolerp.repository;

import com.schoolerp.entity.Subject;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface SubjectRepository extends JpaRepository<Subject, Long> {
    List<Subject> findByClassEntityId(Long classId);

    @Query("SELECT DISTINCT a.subject FROM TeacherSubjectAllocation a WHERE a.teacher.id = :teacherId")
    List<Subject> findByTeacherId(@Param("teacherId") Long teacherId);

    Optional<Subject> findByCode(String code);
}
