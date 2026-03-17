package com.schoolerp.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.schoolerp.dto.request.*;
import com.schoolerp.entity.Notification;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class NotificationTeacherControllerTest {

    @Autowired MockMvc      mockMvc;
    @Autowired ObjectMapper objectMapper;

    static String adminToken;
    static String teacherToken;
    static Long   notificationId;

    @BeforeAll
    static void authenticate(@Autowired MockMvc mvc, @Autowired ObjectMapper mapper) throws Exception {
        adminToken   = login(mvc, mapper, "admin@school.com",   "Admin@123");
        teacherToken = login(mvc, mapper, "teacher@school.com", "Teacher@123");
    }

    static String login(MockMvc mvc, ObjectMapper mapper, String email, String pw) throws Exception {
        var req = new LoginRequest();
        req.setEmail(email); req.setPassword(pw);
        MvcResult r = mvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(mapper.writeValueAsString(req))).andReturn();
        var node = mapper.readTree(r.getResponse().getContentAsString()).get("data");
        return node != null ? node.get("accessToken").asText() : null;
    }

    // ── Teacher tests ─────────────────────────────────────────────────────────

    @Test @Order(1)
    void listTeachers_asAdmin_returnsPaginatedList() throws Exception {
        mockMvc.perform(get("/api/teachers")
                .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content").isArray())
                .andExpect(jsonPath("$.data.totalElements").value(greaterThanOrEqualTo(1)));
    }

    @Test @Order(2)
    void listTeachers_asTeacher_returnsForbidden() throws Exception {
        Assumptions.assumeTrue(teacherToken != null);
        mockMvc.perform(get("/api/teachers")
                .header("Authorization", "Bearer " + teacherToken))
                .andExpect(status().isForbidden());
    }

    @Test @Order(3)
    void getTeacherDashboard_asTeacher_returnsOwnDashboard() throws Exception {
        Assumptions.assumeTrue(teacherToken != null);
        // Teacher ID 1 from seed data
        mockMvc.perform(get("/api/teachers/1/dashboard")
                .header("Authorization", "Bearer " + teacherToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.employeeCode").value("T001"));
    }

    // ── Notification tests ────────────────────────────────────────────────────

    @Test @Order(4)
    void broadcast_asAdmin_succeeds() throws Exception {
        var req = new SendNotificationRequest();
        req.setTitle("School will be closed tomorrow");
        req.setBody("Due to a public holiday, the school will remain closed on 26th Jan.");
        req.setType(Notification.NotificationType.ANNOUNCEMENT);

        mockMvc.perform(post("/api/notifications/broadcast")
                .header("Authorization", "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
    }

    @Test @Order(5)
    void sendNotification_asAdmin_toUser_succeeds() throws Exception {
        var req = new SendNotificationRequest();
        req.setTitle("Fee reminder");
        req.setBody("Your fee is due on 10th December.");
        req.setType(Notification.NotificationType.FEE_REMINDER);
        req.setTargetUserId(1L);

        MvcResult result = mockMvc.perform(post("/api/notifications/send")
                .header("Authorization", "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.title").value("Fee reminder"))
                .andReturn();

        notificationId = objectMapper.readTree(result.getResponse().getContentAsString())
                .get("data").get("id").asLong();
    }

    @Test @Order(6)
    void getMyNotifications_returnsOwnNotifications() throws Exception {
        mockMvc.perform(get("/api/notifications/my")
                .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content").isArray());
    }

    @Test @Order(7)
    void getUnreadCount_returnsNumber() throws Exception {
        mockMvc.perform(get("/api/notifications/unread-count")
                .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").isNumber());
    }

    @Test @Order(8)
    void markNotificationRead_succeeds() throws Exception {
        Assumptions.assumeTrue(notificationId != null);
        mockMvc.perform(put("/api/notifications/" + notificationId + "/read")
                .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk());
    }

    @Test @Order(9)
    void sendNotification_asTeacher_returnsForbidden() throws Exception {
        Assumptions.assumeTrue(teacherToken != null);
        var req = new SendNotificationRequest();
        req.setTitle("Test"); req.setBody("Test body");
        req.setType(Notification.NotificationType.GENERAL);
        req.setTargetUserId(1L);

        mockMvc.perform(post("/api/notifications/send")
                .header("Authorization", "Bearer " + teacherToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isForbidden());
    }
}
