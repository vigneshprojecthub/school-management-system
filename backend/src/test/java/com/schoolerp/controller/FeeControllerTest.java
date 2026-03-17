package com.schoolerp.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.schoolerp.dto.request.*;
import com.schoolerp.entity.FeeComponent;
import com.schoolerp.entity.FeeStructure;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.math.BigDecimal;
import java.util.List;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class FeeControllerTest {

    @Autowired MockMvc      mockMvc;
    @Autowired ObjectMapper objectMapper;

    static String adminToken;
    static Long   structureId;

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
    void getFeeStructures_asAdmin_returnsList() throws Exception {
        mockMvc.perform(get("/api/fee-structures")
                .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data").isArray());
    }

    @Test @Order(2)
    void createFeeStructure_withValidData_returns201() throws Exception {
        var comp = new FeeStructureRequest.FeeComponentRequest();
        comp.setComponentName(FeeComponent.ComponentName.TUITION);
        comp.setAmount(new BigDecimal("5000.00"));
        comp.setOptional(false);

        FeeStructureRequest req = new FeeStructureRequest();
        req.setName("Class 10 Monthly Fee");
        req.setClassId(1L);
        req.setAcademicYearId(1L);
        req.setFrequency(FeeStructure.Frequency.MONTHLY);
        req.setComponents(List.of(comp));

        mockMvc.perform(post("/api/fee-structures")
                .header("Authorization", "Bearer " + adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.name").value("Class 10 Monthly Fee"))
                .andExpect(jsonPath("$.data.components").isArray());
    }

    @Test @Order(3)
    void createFeeStructure_withoutAuth_returnsForbidden() throws Exception {
        FeeStructureRequest req = new FeeStructureRequest();
        req.setName("Test");

        mockMvc.perform(post("/api/fee-structures")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isForbidden());
    }

    @Test @Order(4)
    void getDailyReport_asAdmin_returnsReport() throws Exception {
        mockMvc.perform(get("/api/accounts/report/daily")
                .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.income").exists())
                .andExpect(jsonPath("$.data.expenses").exists());
    }

    @Test @Order(5)
    void getMonthlyReport_asAdmin_returnsReport() throws Exception {
        mockMvc.perform(get("/api/accounts/report/monthly")
                .header("Authorization", "Bearer " + adminToken)
                .param("month", "1")
                .param("year", "2025"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.totalIncome").exists())
                .andExpect(jsonPath("$.data.surplus").exists());
    }
}
