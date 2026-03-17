package com.schoolerp.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.schoolerp.dto.request.*;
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
class AdmissionStudentControllerTest {

    @Autowired MockMvc        mockMvc;
    @Autowired ObjectMapper   objectMapper;

    static String adminToken;
    static Long   admissionId;

    @BeforeAll
    static void authenticate(@Autowired MockMvc mvc, @Autowired ObjectMapper mapper) throws Exception {
        var req = new LoginRequest();
        req.setEmail("admin@school.com");
        req.setPassword("Admin@123");

        MvcResult r = mvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(mapper.writeValueAsString(req)))
                .andReturn();

        adminToken = mapper.readTree(r.getResponse().getContentAsString())
                .get("data").get("accessToken").asText();
    }

    @Test @Order(1)
    void createAdmission_withValidData_returns201() throws Exception {
        AdmissionRequest req = new AdmissionRequest();
        req.setApplicantName("Riya Patel");
        req.setClassApplyingFor("5");
        req.setParentName("Amit Patel");
        req.setParentPhone("9876543210");
        req.setParentEmail("amit.patel@test.com");

        MvcResult result = mockMvc.perform(post("/api/admissions")
                .header("Authorization", "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.applicantName").value("Riya Patel"))
                .andExpect(jsonPath("$.data.status").value("INQUIRY"))
                .andReturn();

        admissionId = objectMapper.readTree(result.getResponse().getContentAsString())
                .get("data").get("id").asLong();
    }

    @Test @Order(2)
    void createAdmission_withMissingRequiredFields_returns400() throws Exception {
        AdmissionRequest req = new AdmissionRequest();
        req.setApplicantName(""); // blank - invalid

        mockMvc.perform(post("/api/admissions")
                .header("Authorization", "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false));
    }

    @Test @Order(3)
    void listAdmissions_asAdmin_returnsPage() throws Exception {
        mockMvc.perform(get("/api/admissions")
                .header("Authorization", "Bearer " + adminToken)
                .param("page", "0")
                .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content").isArray())
                .andExpect(jsonPath("$.data.totalElements").isNumber());
    }

    @Test @Order(4)
    void getAdmission_byId_returnsCorrectRecord() throws Exception {
        Assumptions.assumeTrue(admissionId != null);

        mockMvc.perform(get("/api/admissions/" + admissionId)
                .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value(admissionId));
    }

    @Test @Order(5)
    void updateAdmissionStatus_toUnderReview_succeeds() throws Exception {
        Assumptions.assumeTrue(admissionId != null);

        AdmissionStatusRequest req = new AdmissionStatusRequest();
        req.setStatus(com.schoolerp.entity.Admission.AdmissionStatus.UNDER_REVIEW);
        req.setRemarks("Documents verified");

        mockMvc.perform(put("/api/admissions/" + admissionId + "/status")
                .header("Authorization", "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("UNDER_REVIEW"));
    }

    @Test @Order(6)
    void listStudents_asAdmin_returnsPaginatedList() throws Exception {
        mockMvc.perform(get("/api/students")
                .header("Authorization", "Bearer " + adminToken)
                .param("page", "0")
                .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.content").isArray());
    }

    @Test @Order(7)
    void listStudents_withoutToken_returnsForbidden() throws Exception {
        mockMvc.perform(get("/api/students"))
                .andExpect(status().isForbidden());
    }
}
