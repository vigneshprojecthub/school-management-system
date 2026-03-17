package com.schoolerp.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.schoolerp.entity.Student;
import com.schoolerp.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.*;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.CompletableFuture;

@Slf4j
@Service
@RequiredArgsConstructor
public class AiService {

    private final StudentRepository      studentRepository;
    private final AttendanceService      attendanceService;
    private final StudentFeeRepository   feeRepository;
    private final WebClient.Builder      webClientBuilder;

    @Value("${ai.provider:gemini}")            private String aiProvider;
    @Value("${ai.gemini.api-key:}")            private String geminiApiKey;
    @Value("${ai.gemini.model:gemini-1.5-flash}") private String geminiModel;
    @Value("${ai.gemini.base-url}")            private String geminiBaseUrl;
    @Value("${ai.openai.api-key:}")            private String openaiApiKey;
    @Value("${ai.openai.model:gpt-4o-mini}")   private String openaiModel;
    @Value("${school.name:School}")            private String schoolName;

    // ── Admin chat ─────────────────────────────────────────────────────────────

    public Map<String, Object> adminChat(String question) {
        // Gather live context
        long totalStudents = studentRepository.countAllActive();
        long totalTeachers = studentRepository.countAllActive(); // placeholder

        LocalDate today = LocalDate.now();
        Map<String, Object> attToday = attendanceService.getAbsentToday();
        long absentCount = (long) attToday.getOrDefault("absentCount", 0);
        long presentCount = totalStudents - absentCount;

        String prompt = String.format("""
                You are an AI assistant for %s school administration.
                Today is %s. Here is current school data:
                - Total active students: %d
                - Students present today: %d
                - Students absent today: %d
                
                Answer this question concisely in 2-3 sentences:
                %s
                """,
                schoolName, today, totalStudents, presentCount, absentCount, question);

        String answer = callAi(prompt);

        return Map.of(
                "question", question,
                "answer",   answer,
                "dataUsed", List.of("students", "attendance")
        );
    }

    // ── Student analytics ──────────────────────────────────────────────────────

    @Async
    @Cacheable(value = "aiAnalytics", key = "#studentId + '-' + T(java.time.LocalDate).now().getMonthValue()")
    public CompletableFuture<Map<String, Object>> analyzeStudent(Long studentId) {
        Student student = studentRepository.findById(studentId).orElse(null);
        if (student == null) return CompletableFuture.completedFuture(Map.of("error", "Student not found"));

        LocalDate now = LocalDate.now();
        Map<String, Object> attSummary = attendanceService
                .getStudentMonthlySummary(studentId, now.getMonthValue(), now.getYear());

        double attendancePct = (double) attSummary.getOrDefault("percentage", 0.0);

        String prompt = String.format("""
                You are a school analytics AI. Analyze this student data and respond ONLY in this JSON format:
                {"summary":"...", "keyInsights":["...","..."], "recommendations":["..."], "riskLevel":"LOW|MEDIUM|HIGH"}
                
                Student: %s, Class: %s
                Attendance this month: %.1f%%
                Absent days: %s, Present days: %s
                
                Provide actionable insights for the teacher.
                """,
                student.getUser().getFullName(),
                student.getClassEntity().getFullName(),
                attendancePct,
                attSummary.getOrDefault("absent", 0),
                attSummary.getOrDefault("present", 0));

        String raw = callAi(prompt);
        Map<String, Object> result = parseJsonOrWrap(raw);
        result.put("studentId", studentId);
        result.put("studentName", student.getUser().getFullName());
        return CompletableFuture.completedFuture(result);
    }

    // ── Fee analytics ──────────────────────────────────────────────────────────

    public Map<String, Object> analyzeFeeCollection(Long classId, int month, int year) {
        String prompt = String.format("""
                You are a school finance AI. Based on this data, predict fee collection risks.
                Respond ONLY in JSON: {"prediction":"...", "riskStudents":[], "recommendations":["..."]}
                
                Class ID: %d, Month: %d, Year: %d
                Analyze collection trends and identify likely defaulters.
                """, classId, month, year);

        String raw = callAi(prompt);
        return parseJsonOrWrap(raw);
    }

    // ── Core AI call (switches between Gemini and OpenAI) ─────────────────────

    private String callAi(String prompt) {
        try {
            if ("gemini".equalsIgnoreCase(aiProvider)) {
                return callGemini(prompt);
            } else {
                return callOpenAi(prompt);
            }
        } catch (Exception e) {
            log.error("AI call failed, using fallback", e);
            return "Unable to generate AI insight at this time. Please try again later.";
        }
    }

    private String callGemini(String prompt) {
        String url = geminiBaseUrl + "/models/" + geminiModel + ":generateContent?key=" + geminiApiKey;

        Map<String, Object> body = Map.of(
                "contents", List.of(Map.of(
                        "parts", List.of(Map.of("text", prompt))
                ))
        );

        Map<?, ?> response = webClientBuilder.build()
                .post().uri(url)
                .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .bodyValue(body)
                .retrieve()
                .bodyToMono(Map.class)
                .block();

        if (response == null) return "No response from Gemini.";

        try {
            List<?> candidates = (List<?>) response.get("candidates");
            Map<?, ?> first = (Map<?, ?>) candidates.get(0);
            Map<?, ?> content = (Map<?, ?>) first.get("content");
            List<?> parts = (List<?>) content.get("parts");
            return (String) ((Map<?, ?>) parts.get(0)).get("text");
        } catch (Exception e) {
            log.error("Gemini response parse error", e);
            return "Could not parse AI response.";
        }
    }

    private String callOpenAi(String prompt) {
        Map<String, Object> body = Map.of(
                "model", openaiModel,
                "messages", List.of(
                        Map.of("role", "user", "content", prompt)
                ),
                "max_tokens", 500
        );

        Map<?, ?> response = webClientBuilder.build()
                .post().uri("https://api.openai.com/v1/chat/completions")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + openaiApiKey)
                .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .bodyValue(body)
                .retrieve()
                .bodyToMono(Map.class)
                .block();

        if (response == null) return "No response from OpenAI.";

        try {
            List<?> choices = (List<?>) response.get("choices");
            Map<?, ?> first = (Map<?, ?>) choices.get(0);
            Map<?, ?> message = (Map<?, ?>) first.get("message");
            return (String) message.get("content");
        } catch (Exception e) {
            log.error("OpenAI response parse error", e);
            return "Could not parse AI response.";
        }
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> parseJsonOrWrap(String raw) {
        try {
            // strip markdown code fences if present
            String clean = raw.replaceAll("```json", "").replaceAll("```", "").trim();
            return new ObjectMapper().readValue(clean, Map.class);
        } catch (Exception e) {
            return new LinkedHashMap<>(Map.of("response", raw));
        }
    }
}
