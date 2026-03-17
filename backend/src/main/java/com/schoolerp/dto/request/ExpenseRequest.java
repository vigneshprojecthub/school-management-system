package com.schoolerp.dto.request;
import jakarta.validation.constraints.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
@Data public class ExpenseRequest {
    @NotNull private Long categoryId;
    @NotNull @DecimalMin("0.01") private BigDecimal amount;
    private String description;
    @NotNull private LocalDate date;
    private String vendor;
    private String billNumber;
}
