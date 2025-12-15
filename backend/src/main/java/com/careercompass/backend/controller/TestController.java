package com.careercompass.backend.controller;

import com.careercompass.backend.dto.ApiResponse;
import com.careercompass.backend.service.GeminiService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/test")
@RequiredArgsConstructor
public class TestController {

    private final GeminiService geminiService;

    @GetMapping("/gemini")
    public ResponseEntity<ApiResponse> testGemini() {
        try {
            // Simple test with minimal text
            String testText = "I have experience with Java, Spring Boot, React, and PostgreSQL";
            Map<String, Object> result = geminiService.extractSkillsFromResume(testText);
            return ResponseEntity.ok(new ApiResponse(true, "Gemini API is working", result));
        } catch (Exception e) {
            return ResponseEntity.ok(new ApiResponse(false, "Gemini API failed: " + e.getMessage(), e.getClass().getName()));
        }
    }
}
