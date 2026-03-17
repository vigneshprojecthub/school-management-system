package com.schoolerp.repository;

import com.schoolerp.entity.SalaryPayment;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.math.BigDecimal;
import java.util.*;

@Repository
public interface SalaryPaymentRepository extends JpaRepository<SalaryPayment, Long> {
    Optional<SalaryPayment> findByUserIdAndMonthAndYear(Long userId, int month, int year);
    List<SalaryPayment> findByMonthAndYear(int month, int year);

    @Query("SELECT SUM(sp.netSalary) FROM SalaryPayment sp WHERE sp.status = 'PAID' AND sp.month = :month AND sp.year = :year")
    BigDecimal getTotalPaidSalary(@Param("month") int month, @Param("year") int year);
}
