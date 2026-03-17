package com.schoolerp.repository;

import com.schoolerp.entity.StudentFee;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

@Repository
public interface StudentFeeRepository extends JpaRepository<StudentFee, Long> {
    List<StudentFee> findByStudentIdAndAcademicYearId(Long studentId, Long yearId);
    List<StudentFee> findByStudentId(Long studentId);

    Optional<StudentFee> findByStudentIdAndFeeStructureIdAndMonthAndYear(
            Long studentId, Long structureId, Integer month, int year);

    @Query("SELECT sf FROM StudentFee sf WHERE sf.status NOT IN ('PAID','WAIVED') AND sf.dueDate < :today")
    List<StudentFee> findOverdueFees(@Param("today") LocalDate today);

    @Query("SELECT sf FROM StudentFee sf WHERE sf.dueDate BETWEEN :from AND :to AND sf.status = 'PENDING'")
    List<StudentFee> findDueSoon(@Param("from") LocalDate from, @Param("to") LocalDate to);

    @Query("SELECT SUM(sf.netAmount) FROM StudentFee sf WHERE sf.student.classEntity.id = :classId AND sf.month = :month AND sf.year = :year")
    BigDecimal getTotalBilledByClass(@Param("classId") Long classId, @Param("month") int month, @Param("year") int year);
}
