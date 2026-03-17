package com.schoolerp.scheduler;

import com.schoolerp.entity.*;
import com.schoolerp.repository.*;
import com.schoolerp.service.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class AttendanceScheduler {

    private final AttendanceService  attendanceService;
    private final StudentFeeRepository feeRepository;
    private final NotificationService notificationService;
    private final FeeService         feeService;

    @Value("${attendance.auto-absent-cron:0 59 23 * * *}")
    private String autoAbsentCron;

    // ── Auto-mark absent at 11:59 PM daily ───────────────────────────────────

    @Scheduled(cron = "${attendance.auto-absent-cron:0 59 23 * * *}")
    public void autoMarkAbsent() {
        LocalDate today = LocalDate.now();
        log.info("Running auto-absent scheduler for {}", today);
        try {
            int marked = attendanceService.autoMarkAbsent(today);
            log.info("Auto-marked {} students as absent for {}", marked, today);
        } catch (Exception e) {
            log.error("Auto-absent scheduler error", e);
        }
    }

    // ── Fee reminders at 8 AM daily ────────────────────────────────────────

    @Scheduled(cron = "0 0 8 * * *")
    public void sendFeeReminders() {
        LocalDate from = LocalDate.now();
        LocalDate to   = from.plusDays(3);
        log.info("Running fee reminder scheduler for dues between {} and {}", from, to);

        try {
            List<StudentFee> dueSoon = feeRepository.findDueSoon(from, to);
            log.info("Found {} fees due soon", dueSoon.size());

            for (StudentFee fee : dueSoon) {
                List<Parent> parents = fee.getStudent().getUser() != null
                        ? List.of() // parents fetched separately
                        : List.of();

                notificationService.sendFeeReminder(
                        fee.getStudent().getUser(),
                        fee.getStudent().getUser().getFullName(),
                        fee.getNetAmount().toPlainString(),
                        fee.getDueDate()
                );
            }
        } catch (Exception e) {
            log.error("Fee reminder scheduler error", e);
        }
    }

    // ── Apply late fees at midnight on 1st of each month ─────────────────────

    @Scheduled(cron = "0 0 0 1 * *")
    public void applyLateFees() {
        log.info("Running late fee application scheduler");
        try {
            int updated = feeService.applyLateFeesToOverdue();
            log.info("Applied late fees to {} overdue records", updated);
        } catch (Exception e) {
            log.error("Late fee scheduler error", e);
        }
    }
}
