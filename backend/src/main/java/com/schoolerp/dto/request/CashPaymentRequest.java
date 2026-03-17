package com.schoolerp.dto.request;
import jakarta.validation.constraints.*;
import lombok.Data;
import java.math.BigDecimal;
@Data public class CashPaymentRequest {
    @NotNull @DecimalMin("1.00") private BigDecimal amount;
    private String remarks;
}
