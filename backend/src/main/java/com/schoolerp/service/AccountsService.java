package com.schoolerp.service;

import com.schoolerp.dto.request.ExpenseRequest;
import com.schoolerp.dto.request.SalaryStructureRequest;
import com.schoolerp.entity.*;
import com.schoolerp.exception.*;
import com.schoolerp.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.*;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class AccountsService {

    private final ExpenseRepository         expenseRepository;
    private final ExpenseCategoryRepository categoryRepository;
    private final FeePaymentRepository      feePaymentRepository;
    private final SalaryPaymentRepository   salaryPaymentRepository;

    @Transactional
    public Expense recordExpense(ExpenseRequest req, User createdBy) {
        ExpenseCategory category = categoryRepository.findById(req.getCategoryId())
                .orElseThrow(() -> new EntityNotFoundException("ExpenseCategory", req.getCategoryId()));

        Expense expense = Expense.builder()
                .category(category)
                .amount(req.getAmount())
                .description(req.getDescription())
                .date(req.getDate())
                .vendor(req.getVendor())
                .billNumber(req.getBillNumber())
                .status(Expense.ExpenseStatus.PENDING)
                .createdBy(createdBy)
                .build();
        return expenseRepository.save(expense);
    }

    @Transactional
    public Expense approveExpense(Long id, User approvedBy) {
        Expense expense = expenseRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Expense", id));
        expense.setApprovedBy(approvedBy);
        expense.setStatus(Expense.ExpenseStatus.APPROVED);
        return expenseRepository.save(expense);
    }

    public Map<String, Object> getDailyReport(LocalDate date) {
        LocalDateTime from = date.atStartOfDay();
        LocalDateTime to   = date.atTime(23, 59, 59);

        BigDecimal income = feePaymentRepository.getTotalCollectedByDateRange(from, to);
        List<Expense> expenses = expenseRepository.findByDateBetween(date, date);
        BigDecimal expenseTotal = expenses.stream()
                .filter(e -> e.getStatus() == Expense.ExpenseStatus.APPROVED)
                .map(Expense::getAmount).reduce(BigDecimal.ZERO, BigDecimal::add);

        return Map.of(
                "date",          date,
                "income",        income != null ? income : BigDecimal.ZERO,
                "expenses",      expenseTotal,
                "net",           (income != null ? income : BigDecimal.ZERO).subtract(expenseTotal),
                "expenseDetails", expenses
        );
    }

    public Map<String, Object> getMonthlyReport(int month, int year) {
        BigDecimal income    = feePaymentRepository.getMonthlyCollection(month, year);
        BigDecimal expenses  = expenseRepository.getTotalApprovedByMonth(month, year);
        BigDecimal salaries  = salaryPaymentRepository.getTotalPaidSalary(month, year);

        income    = income   != null ? income   : BigDecimal.ZERO;
        expenses  = expenses != null ? expenses : BigDecimal.ZERO;
        salaries  = salaries != null ? salaries : BigDecimal.ZERO;

        BigDecimal totalExpenses = expenses.add(salaries);
        BigDecimal surplus       = income.subtract(totalExpenses);

        return Map.of(
                "month",         month,
                "year",          year,
                "totalIncome",   income,
                "totalExpenses", totalExpenses,
                "salaries",      salaries,
                "otherExpenses", expenses,
                "surplus",       surplus
        );
    }

    public List<Expense> getPendingApprovals() {
        return expenseRepository.findByStatus(Expense.ExpenseStatus.PENDING);
    }
}
