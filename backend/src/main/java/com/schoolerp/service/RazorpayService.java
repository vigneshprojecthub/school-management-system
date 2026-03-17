package com.schoolerp.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.schoolerp.entity.*;
import com.schoolerp.exception.*;
import com.schoolerp.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.reactive.function.client.WebClient;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class RazorpayService {

    private final StudentFeeRepository feeRepository;
    private final FeePaymentRepository paymentRepository;
    private final WebClient.Builder    webClientBuilder;

    @Value("${razorpay.key}")    private String razorpayKey;
    @Value("${razorpay.secret}") private String razorpaySecret;

    private static final String RAZORPAY_BASE = "https://api.razorpay.com/v1";

    // ── Create Razorpay order ─────────────────────────────────────────────────

    @Transactional
    public Map<String, Object> createOrder(Long studentFeeId, BigDecimal amount, Student student) {
        StudentFee fee = feeRepository.findById(studentFeeId)
                .orElseThrow(() -> new EntityNotFoundException("StudentFee", studentFeeId));

        if (fee.getStatus() == StudentFee.FeeStatus.PAID) {
            throw new BusinessException("Fee already paid.");
        }

        // amount in paise (multiply by 100)
        long amountPaise = amount.multiply(BigDecimal.valueOf(100))
                .setScale(0, RoundingMode.HALF_UP).longValue();

        Map<String, Object> orderBody = Map.of(
                "amount",   amountPaise,
                "currency", "INR",
                "receipt",  "fee_" + studentFeeId + "_" + System.currentTimeMillis(),
                "notes",    Map.of("studentFeeId", studentFeeId, "studentId", student.getId())
        );

        // Call Razorpay API
        String credentials = Base64.getEncoder()
                .encodeToString((razorpayKey + ":" + razorpaySecret).getBytes(StandardCharsets.UTF_8));

        Map<?, ?> razorpayOrder;
        try {
            razorpayOrder = webClientBuilder.build()
                    .post()
                    .uri(RAZORPAY_BASE + "/orders")
                    .header(HttpHeaders.AUTHORIZATION, "Basic " + credentials)
                    .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                    .bodyValue(orderBody)
                    .retrieve()
                    .bodyToMono(Map.class)
                    .block();
        } catch (Exception e) {
            log.error("Razorpay order creation failed", e);
            throw new BusinessException("Payment gateway error. Please try again.");
        }

        if (razorpayOrder == null || !razorpayOrder.containsKey("id")) {
            throw new BusinessException("Invalid response from payment gateway.");
        }

        String orderId = (String) razorpayOrder.get("id");

        // Save pending payment record
        FeePayment payment = FeePayment.builder()
                .studentFee(fee)
                .student(student)
                .paymentMode(FeePayment.PaymentMode.ONLINE)
                .amountPaid(amount)
                .razorpayOrderId(orderId)
                .status(FeePayment.PaymentStatus.PENDING)
                .build();
        paymentRepository.save(payment);

        return Map.of(
                "orderId",  orderId,
                "amount",   amountPaise,
                "currency", "INR",
                "key",      razorpayKey
        );
    }

    // ── Verify payment (HMAC-SHA256) ──────────────────────────────────────────

    @Transactional
    public Map<String, Object> verifyPayment(String orderId, String paymentId, String signature) {
        // 1. Verify signature
        String payload = orderId + "|" + paymentId;
        if (!verifyHmac(payload, signature)) {
            throw new BusinessException("Payment signature verification failed.");
        }

        // 2. Update payment record
        FeePayment payment = paymentRepository.findByRazorpayOrderId(orderId)
                .orElseThrow(() -> new EntityNotFoundException("Payment not found for order: " + orderId));

        payment.setRazorpayPaymentId(paymentId);
        payment.setRazorpaySignature(signature);
        payment.setStatus(FeePayment.PaymentStatus.SUCCESS);
        payment.setPaymentDate(LocalDateTime.now());
        payment.setReceiptNumber(generateReceiptNumber());
        paymentRepository.save(payment);

        // 3. Mark fee as paid
        StudentFee fee = payment.getStudentFee();
        fee.setStatus(StudentFee.FeeStatus.PAID);
        feeRepository.save(fee);

        return Map.of(
                "success",       true,
                "receiptNumber", payment.getReceiptNumber(),
                "paymentId",     paymentId,
                "message",       "Payment successful"
        );
    }

    // ── Webhook handler ───────────────────────────────────────────────────────

    @Transactional
    public void handleWebhook(String payload, String webhookSignature) {
        if (!verifyHmac(payload, webhookSignature)) {
            log.warn("Razorpay webhook signature mismatch — ignoring.");
            return;
        }

        try {
            Map<?, ?> event = new ObjectMapper().readValue(payload, Map.class);
            String eventType = (String) event.get("event");

            if ("payment.captured".equals(eventType)) {
                Map<?, ?> paymentObj = (Map<?, ?>) ((Map<?, ?>) event.get("payload")).get("payment");
                String orderId = (String) ((Map<?, ?>) paymentObj.get("entity")).get("order_id");

                paymentRepository.findByRazorpayOrderId(orderId).ifPresent(p -> {
                    if (p.getStatus() != FeePayment.PaymentStatus.SUCCESS) {
                        p.setStatus(FeePayment.PaymentStatus.SUCCESS);
                        p.setPaymentDate(LocalDateTime.now());
                        paymentRepository.save(p);

                        p.getStudentFee().setStatus(StudentFee.FeeStatus.PAID);
                        feeRepository.save(p.getStudentFee());
                    }
                });
            }
        } catch (Exception e) {
            log.error("Webhook processing error", e);
        }
    }

    // ── Cash payment ──────────────────────────────────────────────────────────

    @Transactional
    public FeePayment recordCashPayment(Long feeId, BigDecimal amount, User collectedBy) {
        StudentFee fee = feeRepository.findById(feeId)
                .orElseThrow(() -> new EntityNotFoundException("StudentFee", feeId));

        FeePayment payment = FeePayment.builder()
                .studentFee(fee)
                .student(fee.getStudent())
                .paymentMode(FeePayment.PaymentMode.CASH)
                .amountPaid(amount)
                .status(FeePayment.PaymentStatus.SUCCESS)
                .paymentDate(LocalDateTime.now())
                .collectedBy(collectedBy)
                .receiptNumber(generateReceiptNumber())
                .build();
        paymentRepository.save(payment);

        fee.setStatus(StudentFee.FeeStatus.PAID);
        feeRepository.save(fee);

        return payment;
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private boolean verifyHmac(String data, String expectedSignature) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(razorpaySecret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            byte[] hash = mac.doFinal(data.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : hash) sb.append(String.format("%02x", b));
            return sb.toString().equals(expectedSignature);
        } catch (Exception e) {
            log.error("HMAC verification error", e);
            return false;
        }
    }

    private String generateReceiptNumber() {
        int year = LocalDateTime.now().getYear();
        long seq  = System.currentTimeMillis() % 1000000;
        return String.format("RCPT-%d-%06d", year, seq);
    }
}
