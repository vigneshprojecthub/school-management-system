package com.schoolerp.dto.request;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
@Data public class GenerateFeesRequest {
    @NotNull private Long classId;
    private Integer month;
    @NotNull private Integer year;
}
