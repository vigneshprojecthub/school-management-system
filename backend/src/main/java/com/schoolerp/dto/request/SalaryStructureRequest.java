package com.schoolerp.dto.request;
import jakarta.validation.constraints.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;
@Data public class SalaryStructureRequest {
    @NotNull @DecimalMin("0") private BigDecimal basic;
    private BigDecimal hra = BigDecimal.ZERO;
    private BigDecimal da = BigDecimal.ZERO;
    private BigDecimal otherAllowances = BigDecimal.ZERO;
    private BigDecimal pfDeduction = BigDecimal.ZERO;
    private BigDecimal taxDeduction = BigDecimal.ZERO;
    @NotNull private LocalDate effectiveFrom;
}
