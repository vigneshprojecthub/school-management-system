package com.schoolerp.dto.request;
import com.schoolerp.entity.StudentAttendance;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import java.time.LocalDate;
import java.util.List;
@Data public class BulkAttendanceRequest {
    @NotNull private Long classId;
    @NotNull private LocalDate date;
    private Integer period;
    @NotNull private List<AttendanceEntry> entries;
    @Data public static class AttendanceEntry {
        @NotNull private Long studentId;
        @NotNull private StudentAttendance.AttendanceStatus status;
        private String remarks;
    }
}
