package com.schoolerp.controller;

import com.schoolerp.dto.request.*;
import com.schoolerp.dto.response.ApiResponse;
import com.schoolerp.entity.*;
import com.schoolerp.exception.EntityNotFoundException;
import com.schoolerp.repository.StudentRepository;
import com.schoolerp.security.CurrentUser;
import com.schoolerp.security.JwtPrincipal;
import com.schoolerp.service.RazorpayService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/payment")
@RequiredArgsConstructor
@Tag(name = "Payments")
public class PaymentController {

    private final RazorpayService   razorpayService;
    private final StudentRepository studentRepository;

    @PostMapping("/create-order")
    @PreAuthorize("hasAnyRole('STUDENT','PARENT')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> createOrder(
            @Valid @RequestBody CreateOrderRequest req,
            @CurrentUser JwtPrincipal principal) {
        Student student = studentRepository.findByUserId(principal.getUserId())
                .orElseThrow(() -> new EntityNotFoundException(
                        "Student not found for logged-in user"));
        return ResponseEntity.ok(ApiResponse.ok(
                razorpayService.createOrder(req.getStudentFeeId(), req.getAmount(), student)));
    }

    @PostMapping("/verify")
    @PreAuthorize("hasAnyRole('STUDENT','PARENT')")
    public ResponseEntity<ApiResponse<Map<String, Object>>> verify(
            @Valid @RequestBody VerifyPaymentRequest req) {
        return ResponseEntity.ok(ApiResponse.ok(
                razorpayService.verifyPayment(
                        req.getRazorpayOrderId(),
                        req.getRazorpayPaymentId(),
                        req.getRazorpaySignature())));
    }

    @PostMapping("/webhook")
    public ResponseEntity<Void> webhook(
            @RequestBody String payload,
            @RequestHeader(value = "X-Razorpay-Signature", required = false) String sig) {
        razorpayService.handleWebhook(payload, sig);
        return ResponseEntity.ok().build();
    }
}
