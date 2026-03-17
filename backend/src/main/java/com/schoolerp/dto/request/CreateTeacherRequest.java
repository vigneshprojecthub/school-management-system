package com.schoolerp.dto.request;
import jakarta.validation.constraints.*;
import lombok.Data;
import java.time.LocalDate;
@Data public class CreateTeacherRequest {
    @NotBlank @Email private String email;
    @NotBlank private String fullName;
    private String phone;
    @NotBlank private String employeeCode;
    private String department;
    private String designation;
    private String qualification;
    private int experienceYears;
    @NotNull private LocalDate joiningDate;
    private boolean isClassTeacher;
    private Long classId;
}
