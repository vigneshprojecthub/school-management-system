package com.schoolerp.dto.request;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.time.LocalDate;
@Data public class CreateStudentRequest {
    @NotNull private Long admissionId;
    @NotNull private Long classId;
    private Integer rollNumber;
    @NotNull private LocalDate admissionDate;
}
