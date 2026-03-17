package com.schoolerp.dto.request;
import com.schoolerp.entity.Admission;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
@Data public class AdmissionStatusRequest {
    @NotNull private Admission.AdmissionStatus status;
    private String remarks;
    private Long classId;
}
