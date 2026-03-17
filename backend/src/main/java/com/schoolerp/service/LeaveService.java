package com.schoolerp.service;

import com.schoolerp.entity.Leave;
import com.schoolerp.entity.User;
import com.schoolerp.exception.*;
import com.schoolerp.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
@RequiredArgsConstructor
public class LeaveService {

    private final LeaveRepository leaveRepository;
    private final UserRepository  userRepository;

    @Transactional
    public Leave apply(Long userId, Leave.LeaveType leaveType,
                       LocalDate from, LocalDate to, String reason) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new EntityNotFoundException("User", userId));

        int days = (int) ChronoUnit.DAYS.between(from, to) + 1;

        Leave leave = Leave.builder()
                .user(user)
                .leaveType(leaveType)
                .fromDate(from)
                .toDate(to)
                .days(days)
                .reason(reason)
                .status(Leave.LeaveStatus.PENDING)
                .build();
        return leaveRepository.save(leave);
    }

    @Transactional
    public Leave approve(Long leaveId, Long approverId) {
        Leave leave = leaveRepository.findById(leaveId)
                .orElseThrow(() -> new EntityNotFoundException("Leave", leaveId));
        User approver = userRepository.findById(approverId)
                .orElseThrow(() -> new EntityNotFoundException("User", approverId));

        leave.setStatus(Leave.LeaveStatus.APPROVED);
        leave.setApprovedBy(approver);
        leave.setApprovedAt(LocalDateTime.now());
        return leaveRepository.save(leave);
    }

    @Transactional
    public Leave reject(Long leaveId, Long approverId) {
        Leave leave = leaveRepository.findById(leaveId)
                .orElseThrow(() -> new EntityNotFoundException("Leave", leaveId));
        User approver = userRepository.findById(approverId)
                .orElseThrow(() -> new EntityNotFoundException("User", approverId));

        leave.setStatus(Leave.LeaveStatus.REJECTED);
        leave.setApprovedBy(approver);
        leave.setApprovedAt(LocalDateTime.now());
        return leaveRepository.save(leave);
    }

    public List<Leave> getByUser(Long userId) {
        return leaveRepository.findByUserId(userId);
    }

    public List<Leave> getPending() {
        return leaveRepository.findByStatus(Leave.LeaveStatus.PENDING);
    }

    public int getLeaveBalance(Long userId, Leave.LeaveType type) {
        // Simple: 12 casual, 10 sick, 15 earned per year; subtract approved
        int total = switch (type) {
            case CASUAL    -> 12;
            case SICK      -> 10;
            case EARNED    -> 15;
            case MATERNITY -> 90;
            case PATERNITY -> 15;
            default        -> 0;
        };
        int used = leaveRepository.findByUserIdAndStatus(userId, Leave.LeaveStatus.APPROVED)
                .stream()
                .filter(l -> l.getLeaveType() == type)
                .mapToInt(Leave::getDays)
                .sum();
        return Math.max(0, total - used);
    }
}
