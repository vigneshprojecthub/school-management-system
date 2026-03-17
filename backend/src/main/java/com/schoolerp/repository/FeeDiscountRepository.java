package com.schoolerp.repository;

import com.schoolerp.entity.FeeDiscount;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface FeeDiscountRepository extends JpaRepository<FeeDiscount, Long> {
    List<FeeDiscount> findByStudentIdAndValidFromLessThanEqualAndValidToGreaterThanEqual(
            Long studentId, LocalDate date1, LocalDate date2);
    List<FeeDiscount> findByStudentId(Long studentId);
}
