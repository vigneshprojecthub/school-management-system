package com.schoolerp.dto.request;
import jakarta.validation.constraints.*;
import lombok.Data;
import java.math.BigDecimal;
@Data public class CreateOrderRequest {
    @NotNull private Long studentFeeId;
    @NotNull @DecimalMin("1.00") private BigDecimal amount;
}
