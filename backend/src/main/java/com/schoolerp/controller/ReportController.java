package com.schoolerp.controller;

import com.schoolerp.service.ReportService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/reports")
@RequiredArgsConstructor
@Tag(name = "Reports")
public class ReportController {

    private final ReportService reportService;

    @GetMapping("/student/{id}/academic")
    @PreAuthorize("hasAnyRole('ADMIN','TEACHER','TRUST')")
    public ResponseEntity<ByteArrayResource> studentReport(@PathVariable Long id) {
        byte[] pdf = reportService.generateStudentReport(id);
        return pdfResponse(pdf, "student-report-" + id + ".pdf");
    }

    @GetMapping("/attendance/{classId}")
    @PreAuthorize("hasAnyRole('ADMIN','TEACHER','TRUST')")
    public ResponseEntity<ByteArrayResource> attendanceReport(
            @PathVariable Long classId,
            @RequestParam int month,
            @RequestParam int year) {
        byte[] pdf = reportService.generateAttendanceReport(classId, month, year);
        return pdfResponse(pdf, "attendance-" + classId + "-" + month + "-" + year + ".pdf");
    }

    @GetMapping("/fee-collection")
    @PreAuthorize("hasAnyRole('ADMIN','TRUST')")
    public ResponseEntity<ByteArrayResource> feeReport(
            @RequestParam int month, @RequestParam int year) {
        byte[] pdf = reportService.generateFeeCollectionReport(month, year);
        return pdfResponse(pdf, "fees-" + month + "-" + year + ".pdf");
    }

    @GetMapping("/salary-register")
    @PreAuthorize("hasAnyRole('ADMIN','TRUST')")
    public ResponseEntity<ByteArrayResource> salaryRegister(
            @RequestParam int month, @RequestParam int year) {
        byte[] pdf = reportService.generateSalaryRegister(month, year);
        return pdfResponse(pdf, "salary-" + month + "-" + year + ".pdf");
    }

    private ResponseEntity<ByteArrayResource> pdfResponse(byte[] data, String filename) {
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                .contentLength(data.length)
                .body(new ByteArrayResource(data));
    }
}
