package com.schoolerp.repository;

import com.schoolerp.entity.FeePayment;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

@Repository
public interface FeePaymentRepository extends JpaRepository<FeePayment, Long> {

    Optional<FeePayment> findByRazorpayOrderId(String orderId);

    List<FeePayment> findByStudentId(Long studentId);

    List<FeePayment> findByStudentFeeId(Long studentFeeId);

    @Query("SELECT SUM(fp.amountPaid) FROM FeePayment fp " +
           "WHERE fp.status = 'SUCCESS' AND fp.paymentDate BETWEEN :from AND :to")
    BigDecimal getTotalCollectedByDateRange(@Param("from") LocalDateTime from,
                                            @Param("to") LocalDateTime to);

    @Query("SELECT SUM(fp.amountPaid) FROM FeePayment fp " +
           "WHERE fp.status = 'SUCCESS' " +
           "AND MONTH(fp.paymentDate) = :month AND YEAR(fp.paymentDate) = :year")
    BigDecimal getMonthlyCollection(@Param("month") int month, @Param("year") int year);
}
