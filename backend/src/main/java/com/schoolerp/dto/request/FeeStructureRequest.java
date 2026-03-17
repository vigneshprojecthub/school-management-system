package com.schoolerp.dto.request;
import com.schoolerp.entity.FeeComponent;
import com.schoolerp.entity.FeeStructure;
import jakarta.validation.constraints.*;
import lombok.Data;
import java.math.BigDecimal;
import java.util.List;
@Data public class FeeStructureRequest {
    @NotBlank private String name;
    @NotNull private Long classId;
    @NotNull private Long academicYearId;
    @NotNull private FeeStructure.Frequency frequency;
    @NotNull private List<FeeComponentRequest> components;
    @Data public static class FeeComponentRequest {
        @NotNull private FeeComponent.ComponentName componentName;
        @NotNull @DecimalMin("0.01") private BigDecimal amount;
        private boolean isOptional;
    }
}
