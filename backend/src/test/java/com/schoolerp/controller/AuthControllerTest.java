package com.schoolerp.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.schoolerp.dto.request.LoginRequest;
import com.schoolerp.dto.request.RegisterRequest;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class AuthControllerTest {

    @Autowired MockMvc mockMvc;
    @Autowired ObjectMapper objectMapper;

    static String accessToken;
    static String refreshToken;

    @Test @Order(1)
    void login_withValidCredentials_returnsTokens() throws Exception {
        LoginRequest req = new LoginRequest();
        req.setEmail("admin@school.com");
        req.setPassword("Admin@123");

        MvcResult result = mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.accessToken").exists())
                .andExpect(jsonPath("$.data.refreshToken").exists())
                .andExpect(jsonPath("$.data.user.roles").isArray())
                .andReturn();

        String body = result.getResponse().getContentAsString();
        var data = objectMapper.readTree(body).get("data");
        accessToken  = data.get("accessToken").asText();
        refreshToken = data.get("refreshToken").asText();
    }

    @Test @Order(2)
    void login_withWrongPassword_returns401() throws Exception {
        LoginRequest req = new LoginRequest();
        req.setEmail("admin@school.com");
        req.setPassword("wrongpassword");

        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isUnauthorized());
    }

    @Test @Order(3)
    void login_withInvalidEmail_returnsValidationError() throws Exception {
        LoginRequest req = new LoginRequest();
        req.setEmail("not-an-email");
        req.setPassword("password123");

        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false));
    }

    @Test @Order(4)
    void getMe_withValidToken_returnsUserInfo() throws Exception {
        Assumptions.assumeTrue(accessToken != null, "Skipping — no token from login test");

        mockMvc.perform(get("/api/auth/me")
                .header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.email").value("admin@school.com"));
    }

    @Test @Order(5)
    void refresh_withValidRefreshToken_returnsNewTokens() throws Exception {
        Assumptions.assumeTrue(refreshToken != null, "Skipping — no refresh token");

        mockMvc.perform(post("/api/auth/refresh")
                .param("refreshToken", refreshToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.accessToken").exists());
    }

    @Test @Order(6)
    void protectedEndpoint_withoutToken_returns403() throws Exception {
        mockMvc.perform(get("/api/students"))
                .andExpect(status().isForbidden());
    }

    @Test @Order(7)
    void register_withDuplicateEmail_returns409() throws Exception {
        RegisterRequest req = new RegisterRequest();
        req.setEmail("admin@school.com"); // already exists
        req.setPassword("Password@123");
        req.setFullName("Test User");
        req.setRole("TEACHER");

        mockMvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(req)))
                .andExpect(status().isConflict());
    }
}
