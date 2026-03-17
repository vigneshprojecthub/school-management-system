package com.schoolerp.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for Razorpay HMAC signature verification.
 * These run without Spring context — pure unit tests.
 */
@ExtendWith(MockitoExtension.class)
class RazorpaySignatureTest {

    private static final String TEST_SECRET = "test_razorpay_secret_key";

    @Test
    void generateAndVerify_validSignature_passes() throws Exception {
        String orderId    = "order_test123";
        String paymentId  = "pay_test456";
        String payload    = orderId + "|" + paymentId;

        // Generate HMAC-SHA256
        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec(TEST_SECRET.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
        byte[] hash = mac.doFinal(payload.getBytes(StandardCharsets.UTF_8));
        StringBuilder sb = new StringBuilder();
        for (byte b : hash) sb.append(String.format("%02x", b));
        String generatedSig = sb.toString();

        // Verify via the service method
        RazorpayService service = new RazorpayService(null, null, null);
        ReflectionTestUtils.setField(service, "razorpaySecret", TEST_SECRET);

        // Use reflection to call private verifyHmac
        java.lang.reflect.Method method = RazorpayService.class
                .getDeclaredMethod("verifyHmac", String.class, String.class);
        method.setAccessible(true);

        boolean result = (boolean) method.invoke(service, payload, generatedSig);
        assertTrue(result, "Valid HMAC signature should verify successfully");
    }

    @Test
    void verifyHmac_withTamperedSignature_fails() throws Exception {
        RazorpayService service = new RazorpayService(null, null, null);
        ReflectionTestUtils.setField(service, "razorpaySecret", TEST_SECRET);

        java.lang.reflect.Method method = RazorpayService.class
                .getDeclaredMethod("verifyHmac", String.class, String.class);
        method.setAccessible(true);

        boolean result = (boolean) method.invoke(service,
                "order_test123|pay_test456", "tampered_signature_value");
        assertFalse(result, "Tampered signature should fail verification");
    }

    @Test
    void receiptNumberFormat_isCorrect() throws Exception {
        RazorpayService service = new RazorpayService(null, null, null);

        java.lang.reflect.Method method = RazorpayService.class
                .getDeclaredMethod("generateReceiptNumber");
        method.setAccessible(true);

        String receipt = (String) method.invoke(service);
        assertNotNull(receipt);
        assertTrue(receipt.startsWith("RCPT-"), "Receipt should start with RCPT-");
        assertEquals(3, receipt.split("-").length, "Receipt should have format RCPT-YEAR-SEQ");
    }
}
