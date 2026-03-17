package com.schoolerp.service;

import com.itextpdf.text.*;
import com.itextpdf.text.pdf.*;
import com.itextpdf.text.pdf.draw.LineSeparator;
import com.schoolerp.entity.*;
import com.schoolerp.exception.EntityNotFoundException;
import com.schoolerp.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ReportService {

    private final StudentRepository      studentRepository;
    private final StudentAttendanceRepository attendanceRepository;
    private final StudentFeeRepository   feeRepository;
    private final SalaryPaymentRepository salaryPaymentRepository;

    @Value("${school.name:St. Mary's School}")
    private String schoolName;

    private static final Font TITLE_FONT  = new Font(Font.FontFamily.HELVETICA, 18, Font.BOLD);
    private static final Font HEADER_FONT = new Font(Font.FontFamily.HELVETICA, 12, Font.BOLD);
    private static final Font BODY_FONT   = new Font(Font.FontFamily.HELVETICA, 10, Font.NORMAL);
    private static final Font SMALL_FONT  = new Font(Font.FontFamily.HELVETICA, 9, Font.NORMAL, BaseColor.DARK_GRAY);

    // ── Student academic report ───────────────────────────────────────────────

    public byte[] generateStudentReport(Long studentId) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new EntityNotFoundException("Student", studentId));

        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Document doc = new Document(PageSize.A4, 36, 36, 54, 36);
            PdfWriter.getInstance(doc, out);
            doc.open();

            addHeader(doc, "Student Academic Report");
            addLine(doc);

            // Student info table
            PdfPTable info = new PdfPTable(2);
            info.setWidthPercentage(100);
            info.setSpacingBefore(12);
            addInfoRow(info, "Name",             student.getUser().getFullName());
            addInfoRow(info, "Admission No.",    student.getAdmissionNumber());
            addInfoRow(info, "Class",            student.getClassEntity().getFullName());
            addInfoRow(info, "Date of Birth",    student.getDateOfBirth().toString());
            addInfoRow(info, "Status",           student.getStatus().name());
            doc.add(info);

            // Attendance summary
            doc.add(new Paragraph("\nAttendance Summary", HEADER_FONT));
            LocalDate now = LocalDate.now();
            List<Object[]> summary = attendanceRepository.getMonthlyAttendanceSummary(
                    student.getClassEntity().getId(), now.getMonthValue(), now.getYear());

            PdfPTable attTable = new PdfPTable(3);
            attTable.setWidthPercentage(60);
            attTable.setSpacingBefore(8);
            addTableHeader(attTable, "Present", "Absent", "Total");
            summary.stream()
                .filter(r -> student.getId().equals(((Number) r[0]).longValue()))
                .findFirst()
                .ifPresent(r -> {
                    attTable.addCell(cell(r[2] != null ? r[2].toString() : "0"));
                    attTable.addCell(cell(r[3] != null ? r[3].toString() : "0"));
                    attTable.addCell(cell(r[4] != null ? r[4].toString() : "0"));
                });
            doc.add(attTable);

            // Fee summary
            doc.add(new Paragraph("\nFee Summary", HEADER_FONT));
            List<StudentFee> fees = feeRepository.findByStudentId(studentId);
            PdfPTable feeTable = new PdfPTable(4);
            feeTable.setWidthPercentage(100);
            feeTable.setSpacingBefore(8);
            addTableHeader(feeTable, "Month/Year", "Amount", "Status", "Due Date");
            fees.forEach(f -> {
                feeTable.addCell(cell((f.getMonth() != null ? f.getMonth() : "-") + "/" + f.getYear()));
                feeTable.addCell(cell("₹" + f.getNetAmount().toPlainString()));
                feeTable.addCell(cell(f.getStatus().name()));
                feeTable.addCell(cell(f.getDueDate().toString()));
            });
            doc.add(feeTable);

            addFooter(doc);
            doc.close();
            return out.toByteArray();

        } catch (Exception e) {
            log.error("Error generating student report", e);
            throw new RuntimeException("Report generation failed", e);
        }
    }

    // ── Attendance report ─────────────────────────────────────────────────────

    public byte[] generateAttendanceReport(Long classId, int month, int year) {
        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Document doc = new Document(PageSize.A4.rotate(), 36, 36, 54, 36);
            PdfWriter.getInstance(doc, out);
            doc.open();

            addHeader(doc, "Attendance Report — Month " + month + "/" + year);
            addLine(doc);

            List<Object[]> rows = attendanceRepository.getMonthlyAttendanceSummary(classId, month, year);

            PdfPTable table = new PdfPTable(5);
            table.setWidthPercentage(100);
            table.setSpacingBefore(12);
            table.setWidths(new float[]{3f, 1.5f, 1.5f, 1.5f, 1.5f});
            addTableHeader(table, "Student Name", "Present", "Absent", "Total Days", "Percentage");

            for (Object[] row : rows) {
                long p = row[2] != null ? ((Number) row[2]).longValue() : 0;
                long t = row[4] != null ? ((Number) row[4]).longValue() : 0;
                double pct = t > 0 ? Math.round(p * 100.0 / t * 10.0) / 10.0 : 0;

                table.addCell(cell(row[1] != null ? row[1].toString() : ""));
                table.addCell(cell(String.valueOf(p)));
                table.addCell(cell(row[3] != null ? row[3].toString() : "0"));
                table.addCell(cell(String.valueOf(t)));
                table.addCell(cell(pct + "%"));
            }
            doc.add(table);
            addFooter(doc);
            doc.close();
            return out.toByteArray();

        } catch (Exception e) {
            log.error("Error generating attendance report", e);
            throw new RuntimeException("Report generation failed", e);
        }
    }

    // ── Fee collection report ─────────────────────────────────────────────────

    public byte[] generateFeeCollectionReport(int month, int year) {
        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Document doc = new Document(PageSize.A4, 36, 36, 54, 36);
            PdfWriter.getInstance(doc, out);
            doc.open();

            addHeader(doc, "Fee Collection Report — " + month + "/" + year);
            addLine(doc);

            List<StudentFee> fees = feeRepository.findByStudentId(-1L); // placeholder

            BigDecimal total   = BigDecimal.ZERO;
            BigDecimal collected = BigDecimal.ZERO;

            PdfPTable table = new PdfPTable(5);
            table.setWidthPercentage(100);
            table.setSpacingBefore(12);
            addTableHeader(table, "Student", "Admission No.", "Amount", "Status", "Due Date");

            doc.add(table);

            doc.add(new Paragraph("\nTotal Billed : ₹" + total.toPlainString(), HEADER_FONT));
            doc.add(new Paragraph("Collected    : ₹" + collected.toPlainString(), HEADER_FONT));
            doc.add(new Paragraph("Pending      : ₹" + total.subtract(collected).toPlainString(), HEADER_FONT));

            addFooter(doc);
            doc.close();
            return out.toByteArray();

        } catch (Exception e) {
            log.error("Error generating fee report", e);
            throw new RuntimeException("Report generation failed", e);
        }
    }

    // ── Salary register ───────────────────────────────────────────────────────

    public byte[] generateSalaryRegister(int month, int year) {
        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Document doc = new Document(PageSize.A4.rotate(), 36, 36, 54, 36);
            PdfWriter.getInstance(doc, out);
            doc.open();

            addHeader(doc, "Salary Register — " + month + "/" + year);
            addLine(doc);

            List<SalaryPayment> payments = salaryPaymentRepository.findByMonthAndYear(month, year);

            PdfPTable table = new PdfPTable(6);
            table.setWidthPercentage(100);
            table.setSpacingBefore(12);
            table.setWidths(new float[]{3f, 2f, 2f, 2f, 2f, 1.5f});
            addTableHeader(table, "Employee", "Gross Salary", "Deductions", "Net Salary", "Payment Mode", "Status");

            BigDecimal totalNet = BigDecimal.ZERO;
            for (SalaryPayment sp : payments) {
                table.addCell(cell(sp.getUser().getFullName()));
                table.addCell(cell("₹" + sp.getGrossSalary().toPlainString()));
                table.addCell(cell("₹" + sp.getDeductions().toPlainString()));
                table.addCell(cell("₹" + sp.getNetSalary().toPlainString()));
                table.addCell(cell(sp.getPaymentMode() != null ? sp.getPaymentMode().name() : "—"));
                table.addCell(cell(sp.getStatus().name()));
                totalNet = totalNet.add(sp.getNetSalary());
            }
            doc.add(table);
            doc.add(new Paragraph("\nTotal Net Salary Paid: ₹" + totalNet.toPlainString(), HEADER_FONT));

            addFooter(doc);
            doc.close();
            return out.toByteArray();

        } catch (Exception e) {
            log.error("Error generating salary register", e);
            throw new RuntimeException("Report generation failed", e);
        }
    }

    // ── PDF helpers ───────────────────────────────────────────────────────────

    private void addHeader(Document doc, String title) throws DocumentException {
        Paragraph school = new Paragraph(schoolName, TITLE_FONT);
        school.setAlignment(Element.ALIGN_CENTER);
        doc.add(school);
        Paragraph t = new Paragraph(title, HEADER_FONT);
        t.setAlignment(Element.ALIGN_CENTER);
        t.setSpacingBefore(4);
        doc.add(t);
        Paragraph date = new Paragraph("Generated: " + LocalDate.now().format(DateTimeFormatter.ofPattern("dd MMM yyyy")), SMALL_FONT);
        date.setAlignment(Element.ALIGN_CENTER);
        doc.add(date);
    }

    private void addLine(Document doc) throws DocumentException {
        LineSeparator ls = new LineSeparator();
        ls.setLineColor(new BaseColor(37, 99, 235));
        doc.add(new Chunk(ls));
    }

    private void addFooter(Document doc) throws DocumentException {
        doc.add(new Paragraph("\n"));
        Paragraph footer = new Paragraph("This is a system-generated report from " + schoolName, SMALL_FONT);
        footer.setAlignment(Element.ALIGN_CENTER);
        doc.add(footer);
    }

    private void addInfoRow(PdfPTable table, String label, String value) {
        PdfPCell lbl = new PdfPCell(new Phrase(label, HEADER_FONT));
        lbl.setBorder(Rectangle.NO_BORDER);
        lbl.setPadding(4);
        PdfPCell val = new PdfPCell(new Phrase(value != null ? value : "—", BODY_FONT));
        val.setBorder(Rectangle.NO_BORDER);
        val.setPadding(4);
        table.addCell(lbl);
        table.addCell(val);
    }

    private void addTableHeader(PdfPTable table, String... headers) {
        for (String h : headers) {
            PdfPCell cell = new PdfPCell(new Phrase(h, HEADER_FONT));
            cell.setBackgroundColor(new BaseColor(219, 234, 254));
            cell.setPadding(6);
            table.addCell(cell);
        }
    }

    private PdfPCell cell(String text) {
        PdfPCell c = new PdfPCell(new Phrase(text != null ? text : "—", BODY_FONT));
        c.setPadding(5);
        return c;
    }
}
