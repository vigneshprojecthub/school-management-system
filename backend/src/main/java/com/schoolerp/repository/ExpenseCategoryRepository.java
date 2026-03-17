package com.schoolerp.repository;

import com.schoolerp.entity.ExpenseCategory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ExpenseCategoryRepository extends JpaRepository<ExpenseCategory, Long> {
    java.util.Optional<ExpenseCategory> findByName(String name);
}
