package com.schoolerp.dto.request;
import com.schoolerp.entity.Student;
import jakarta.validation.constraints.*;
import lombok.Data;
import java.time.LocalDate;
@Data public class AdmissionRequest {
    @NotBlank private String applicantName;
    private LocalDate dob;
    private Student.Gender gender;
    @NotBlank private String classApplyingFor;
    @NotBlank private String parentName;
    @NotBlank private String parentPhone;
    private String parentEmail;
    private String address;
    private String previousSchool;
}
