package com.schoolerp.repository;

import com.schoolerp.entity.Expense;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface ExpenseRepository extends JpaRepository<Expense, Long> {
    List<Expense> findByDateBetween(LocalDate from, LocalDate to);
    List<Expense> findByStatus(Expense.ExpenseStatus status);

    @Query("SELECT SUM(e.amount) FROM Expense e WHERE e.status = 'APPROVED' AND MONTH(e.date) = :month AND YEAR(e.date) = :year")
    BigDecimal getTotalApprovedByMonth(@Param("month") int month, @Param("year") int year);
}
