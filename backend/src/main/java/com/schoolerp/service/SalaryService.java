package com.schoolerp.service;

import com.schoolerp.dto.request.SalaryStructureRequest;
import com.schoolerp.entity.*;
import com.schoolerp.exception.*;
import com.schoolerp.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

@Service
@RequiredArgsConstructor
public class SalaryService {

    private final SalaryStructureRepository structureRepository;
    private final SalaryPaymentRepository   paymentRepository;
    private final UserRepository            userRepository;

    @Transactional
    public SalaryStructure setStructure(Long userId, SalaryStructureRequest req) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException("User", userId));

        SalaryStructure structure = SalaryStructure.builder()
                .user(user)
                .basic(req.getBasic())
                .hra(req.getHra())
                .da(req.getDa())
                .otherAllowances(req.getOtherAllowances())
                .pfDeduction(req.getPfDeduction())
                .taxDeduction(req.getTaxDeduction())
                .effectiveFrom(req.getEffectiveFrom())
                .build();
        return structureRepository.save(structure);
    }

    @Transactional
    public Map<String, Object> generateMonthly(int month, int year) {
        List<User> allUsers = userRepository.findAll();
        int generated = 0, skipped = 0;

        for (User user : allUsers) {
            Optional<SalaryStructure> structOpt = structureRepository
                    .findTopByUserIdOrderByEffectiveFromDesc(user.getId());
            if (structOpt.isEmpty()) { skipped++; continue; }

            Optional<SalaryPayment> existing = paymentRepository
                    .findByUserIdAndMonthAndYear(user.getId(), month, year);
            if (existing.isPresent()) { skipped++; continue; }

            SalaryStructure s = structOpt.get();
            BigDecimal gross = s.getBasic().add(s.getHra()).add(s.getDa()).add(s.getOtherAllowances());
            BigDecimal deductions = s.getPfDeduction().add(s.getTaxDeduction());
            BigDecimal net = gross.subtract(deductions);

            SalaryPayment payment = SalaryPayment.builder()
                    .user(user)
                    .month(month)
                    .year(year)
                    .grossSalary(gross)
                    .deductions(deductions)
                    .netSalary(net)
                    .status(SalaryPayment.SalaryStatus.PENDING)
                    .build();
            paymentRepository.save(payment);
            generated++;
        }

        return Map.of("generated", generated, "skipped", skipped, "month", month, "year", year);
    }

    @Transactional
    public SalaryPayment processPayment(Long salaryPaymentId, String mode, String ref) {
        SalaryPayment payment = paymentRepository.findById(salaryPaymentId)
                .orElseThrow(() -> new EntityNotFoundException("SalaryPayment", salaryPaymentId));
        payment.setStatus(SalaryPayment.SalaryStatus.PAID);
        payment.setPaymentDate(LocalDate.now());
        payment.setPaymentMode(SalaryPayment.PaymentMode.valueOf(mode.toUpperCase()));
        payment.setTransactionRef(ref);
        return paymentRepository.save(payment);
    }

    public Optional<SalaryPayment> getSlip(Long userId, int month, int year) {
        return paymentRepository.findByUserIdAndMonthAndYear(userId, month, year);
    }

    public List<SalaryPayment> getMonthlyRegister(int month, int year) {
        return paymentRepository.findByMonthAndYear(month, year);
    }
}
