package com.schoolerp.service;

import com.schoolerp.dto.request.SendNotificationRequest;
import com.schoolerp.entity.*;
import com.schoolerp.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.*;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final UserRepository         userRepository;
    private final ParentRepository       parentRepository;
    private final StudentRepository      studentRepository;
    private final JavaMailSender         mailSender;

    @Value("${school.name:School}")
    private String schoolName;

    @Value("${spring.mail.username:noreply@school.com}")
    private String fromEmail;

    // ── Send to specific user ─────────────────────────────────────────────────

    @Transactional
    public Notification sendToUser(Long userId, String title, String body,
                                   Notification.NotificationType type, User createdBy) {
        User target = userRepository.findById(userId)
                .orElseThrow(() -> new com.schoolerp.exception.EntityNotFoundException("User", userId));

        Notification notif = Notification.builder()
                .title(title)
                .body(body)
                .type(type)
                .targetUser(target)
                .read(false)
                .createdBy(createdBy)
                .priority(Notification.Priority.NORMAL)
                .build();
        return notificationRepository.save(notif);
    }

    // ── Send to role ──────────────────────────────────────────────────────────

    @Transactional
    public void sendToRole(String role, String title, String body,
                           Notification.NotificationType type, User createdBy) {
        Notification notif = Notification.builder()
                .title(title)
                .body(body)
                .type(type)
                .targetRole(role)
                .read(false)
                .createdBy(createdBy)
                .priority(Notification.Priority.NORMAL)
                .build();
        notificationRepository.save(notif);
    }

    // ── Broadcast to all ──────────────────────────────────────────────────────

    @Transactional
    public void broadcast(String title, String body, User createdBy) {
        Notification notif = Notification.builder()
                .title(title)
                .body(body)
                .type(Notification.NotificationType.ANNOUNCEMENT)
                .targetRole("ALL")
                .read(false)
                .createdBy(createdBy)
                .priority(Notification.Priority.NORMAL)
                .build();
        notificationRepository.save(notif);
    }

    // ── Mark as read ──────────────────────────────────────────────────────────

    @Transactional
    public void markRead(Long notifId, Long userId) {
        notificationRepository.findById(notifId).ifPresent(n -> {
            if (n.getTargetUser() != null && n.getTargetUser().getId().equals(userId)) {
                n.setRead(true);
                notificationRepository.save(n);
            }
        });
    }

    public long getUnreadCount(Long userId) {
        return notificationRepository.countByTargetUserIdAndRead(userId, false);
    }

    public Page<Notification> getUserNotifications(Long userId, Pageable pageable) {
        return notificationRepository.findByTargetUserIdOrderBySentAtDesc(userId, pageable);
    }

    // ── Absence alerts (called from AttendanceService) ────────────────────────

    @Async
    @Transactional
    public void sendAbsenceAlerts(List<Long> studentIds, LocalDate date) {
        for (Long studentId : studentIds) {
            studentRepository.findById(studentId).ifPresent(student -> {
                List<Parent> parents = parentRepository.findByStudentId(studentId);
                String subject = schoolName + " — Absence Alert";
                String body = String.format(
                        "Dear Parent,\n\nYour child %s was marked absent on %s.\n\nPlease contact the school if needed.\n\nRegards,\n%s",
                        student.getUser().getFullName(), date, schoolName);

                parents.forEach(parent -> {
                    if (parent.getUser().getEmail() != null) {
                        sendEmailAsync(parent.getUser().getEmail(), subject, body);
                    }
                    // also save in-app notification
                    Notification notif = Notification.builder()
                            .title("Absence Alert — " + date)
                            .body(body)
                            .type(Notification.NotificationType.ABSENCE_ALERT)
                            .targetUser(parent.getUser())
                            .read(false)
                            .priority(Notification.Priority.HIGH)
                            .build();
                    notificationRepository.save(notif);
                });
            });
        }
    }

    // ── Fee reminders ─────────────────────────────────────────────────────────

    @Async
    public void sendFeeReminder(User user, String studentName, String amount, LocalDate dueDate) {
        String subject = schoolName + " — Fee Reminder";
        String body = String.format(
                "Dear %s,\n\nThis is a reminder that fee of ₹%s for %s is due on %s.\n\nPlease pay before the due date to avoid late charges.\n\nRegards,\n%s",
                user.getFullName(), amount, studentName, dueDate, schoolName);
        sendEmailAsync(user.getEmail(), subject, body);
    }

    // ── Async email sender ────────────────────────────────────────────────────

    @Async
    public void sendEmailAsync(String to, String subject, String body) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(to);
            message.setSubject(subject);
            message.setText(body);
            mailSender.send(message);
            log.debug("Email sent to {}: {}", to, subject);
        } catch (Exception e) {
            log.error("Failed to send email to {}: {}", to, e.getMessage());
        }
    }
}
