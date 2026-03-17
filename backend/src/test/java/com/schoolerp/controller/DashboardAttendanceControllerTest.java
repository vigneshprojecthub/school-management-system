package com.schoolerp.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.schoolerp.dto.request.*;
import com.schoolerp.entity.StudentAttendance;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.time.LocalDate;
import java.util.List;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class DashboardAttendanceControllerTest {

    @Autowired MockMvc      mockMvc;
    @Autowired ObjectMapper objectMapper;

    static String adminToken;
    static String teacherToken;
    static String studentToken;
    static String parentToken;

    @BeforeAll
    static void authenticate(@Autowired MockMvc mvc, @Autowired ObjectMapper mapper) throws Exception {
        adminToken   = getToken(mvc, mapper, "admin@school.com",   "Admin@123");
        teacherToken = getToken(mvc, mapper, "teacher@school.com", "Teacher@123");
        studentToken = getToken(mvc, mapper, "st-2024-0001@student.school.com", "Student@123");
        parentToken  = getToken(mvc, mapper, "parent@school.com",  "Parent@123");
    }

    private static String getToken(MockMvc mvc, ObjectMapper mapper,
                                    String email, String password) throws Exception {
        var req = new LoginRequest();
        req.setEmail(email);
        req.setPassword(password);
        MvcResult r = mvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(mapper.writeValueAsString(req)))
                .andReturn();
        var tree = mapper.readTree(r.getResponse().getContentAsString());
        var data = tree.get("data");
        return data != null && data.get("accessToken") != null
                ? data.get("accessToken").asText() : null;
    }

    // ── Admin dashboard ───────────────────────────────────────────────────────

    @Test @Order(1)
    void adminDashboard_asAdmin_returnsStats() throws Exception {
        mockMvc.perform(get("/api/dashboard/admin")
                .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalStudents").exists())
                .andExpect(jsonPath("$.data.totalTeachers").exists())
                .andExpect(jsonPath("$.data.monthlyFeeTrend").isArray());
    }

    @Test @Order(2)
    void adminDashboard_asStudent_returnsForbidden() throws Exception {
        Assumptions.assumeTrue(studentToken != null);
        mockMvc.perform(get("/api/dashboard/admin")
                .header("Authorization", "Bearer " + studentToken))
                .andExpect(status().isForbidden());
    }

    @Test @Order(3)
    void trustDashboard_asTrust_returnsForbidden_whenLoggedAsAdmin() throws Exception {
        // TRUST role required — admin does not have TRUST role
        mockMvc.perform(get("/api/dashboard/trust")
                .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isForbidden());
    }

    @Test @Order(4)
    void parentDashboard_asParent_returnsChildData() throws Exception {
        Assumptions.assumeTrue(parentToken != null);
        mockMvc.perform(get("/api/dashboard/parent")
                .header("Authorization", "Bearer " + parentToken))
                .andExpect(status().isOk());
    }

    // ── Attendance ────────────────────────────────────────────────────────────

    @Test @Order(5)
    void bulkMarkAttendance_asTeacher_succeeds() throws Exception {
        Assumptions.assumeTrue(teacherToken != null);

        var entry = new BulkAttendanceRequest.AttendanceEntry();
        entry.setStudentId(1L);
        entry.setStatus(StudentAttendance.AttendanceStatus.PRESENT);

        var req = new BulkAttendanceRequest();
        req.setClassId(1L);
        req.setDate(LocalDate.now());
        req.setEntries(List.of(entry));

        mockMvc.perform(post("/api/attendance/students/bulk")
                .header("Authorization", "Bearer " + teacherToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
    }

    @Test @Order(6)
    void bulkMarkAttendance_asStudent_returnsForbidden() throws Exception {
        Assumptions.assumeTrue(studentToken != null);

        var req = new BulkAttendanceRequest();
        req.setClassId(1L);
        req.setDate(LocalDate.now());
        req.setEntries(List.of());

        mockMvc.perform(post("/api/attendance/students/bulk")
                .header("Authorization", "Bearer " + studentToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isForbidden());
    }

    @Test @Order(7)
    void getStudentAttendance_asAdmin_returnsMonthSummary() throws Exception {
        mockMvc.perform(get("/api/attendance/students/1")
                .header("Authorization", "Bearer " + adminToken)
                .param("month", String.valueOf(LocalDate.now().getMonthValue()))
                .param("year",  String.valueOf(LocalDate.now().getYear())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.studentId").value(1))
                .andExpect(jsonPath("$.data.percentage").exists());
    }

    @Test @Order(8)
    void getClassAttendanceToday_asTeacher_returnsList() throws Exception {
        Assumptions.assumeTrue(teacherToken != null);
        mockMvc.perform(get("/api/attendance/class/1/today")
                .header("Authorization", "Bearer " + teacherToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").isArray());
    }

    @Test @Order(9)
    void getAbsenteesToday_asAdmin_returnsAbsenceData() throws Exception {
        mockMvc.perform(get("/api/attendance/absentees/today")
                .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.date").exists());
    }
}
