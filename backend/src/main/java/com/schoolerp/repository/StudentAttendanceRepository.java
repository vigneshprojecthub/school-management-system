package com.schoolerp.repository;

import com.schoolerp.entity.StudentAttendance;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface StudentAttendanceRepository extends JpaRepository<StudentAttendance, Long> {

    List<StudentAttendance> findByClassEntityIdAndDate(Long classId, LocalDate date);

    List<StudentAttendance> findByStudentIdAndDateBetween(Long studentId, LocalDate from, LocalDate to);

    @Query("SELECT COUNT(a) FROM StudentAttendance a " +
           "WHERE a.student.id = :sid AND a.status = :status " +
           "AND a.date BETWEEN :from AND :to")
    long countByStudentAndStatusAndDateRange(
            @Param("sid") Long studentId,
            @Param("status") StudentAttendance.AttendanceStatus status,
            @Param("from") LocalDate from,
            @Param("to") LocalDate to);

    @Query("SELECT a.student.id FROM StudentAttendance a " +
           "WHERE a.classEntity.id = :classId AND a.date = :date")
    List<Long> findMarkedStudentIds(@Param("classId") Long classId, @Param("date") LocalDate date);

    @Query(value = """
            SELECT s.id, u.full_name,
                   SUM(CASE WHEN a.status = 'PRESENT' THEN 1 ELSE 0 END) AS present_days,
                   SUM(CASE WHEN a.status = 'ABSENT'  THEN 1 ELSE 0 END) AS absent_days,
                   COUNT(a.id) AS total_days
            FROM students s
            JOIN users u ON s.user_id = u.id
            LEFT JOIN student_attendance a
                   ON a.student_id = s.id
                  AND MONTH(a.date) = :month
                  AND YEAR(a.date)  = :year
            WHERE s.class_id = :classId
            GROUP BY s.id, u.full_name
            """, nativeQuery = true)
    List<Object[]> getMonthlyAttendanceSummary(@Param("classId") Long classId,
                                               @Param("month") int month,
                                               @Param("year") int year);
}
