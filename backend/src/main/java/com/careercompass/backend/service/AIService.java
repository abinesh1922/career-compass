package com.careercompass.backend.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

@Slf4j
@Service
public class AIService {

    @Value("${ai.service.url:http://localhost:5001}")
    private String aiServiceUrl;

    private final RestTemplate restTemplate = new RestTemplate();

    /**
     * Analyze resume using AI microservice
     */
    public Map<String, Object> analyzeResume(MultipartFile file) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.MULTIPART_FORM_DATA);

            MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
            body.add("file", new ByteArrayResource(file.getBytes()) {
                @Override
                public String getFilename() {
                    return file.getOriginalFilename();
                }
            });

            HttpEntity<MultiValueMap<String, Object>> requestEntity = new HttpEntity<>(body, headers);

            String url = aiServiceUrl + "/analyze-resume";
            log.info("Calling AI service at: {}", url);
            
            ResponseEntity<Map> response = restTemplate.postForEntity(url, requestEntity, Map.class);

            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                Map<String, Object> result = (Map<String, Object>) response.getBody().get("data");
                log.info("AI analysis successful: {} skills found", result.get("total_skills_found"));
                return result;
            }
            
            log.warn("AI service returned non-OK status: {}", response.getStatusCode());
            return Map.of("skills", List.of(), "total_skills_found", 0);
        } catch (Exception e) {
            log.error("Failed to analyze resume with AI service", e);
            return Map.of("skills", List.of(), "total_skills_found", 0, "error", e.getMessage());
        }
    }

    /**
     * Match resume against job requirements using AI
     */
    public Map<String, Object> matchJob(List<String> resumeSkills, List<String> jobRequirements,
                                        Integer resumeExperience, Integer requiredExperience) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            Map<String, Object> requestBody = Map.of(
                "resume_skills", resumeSkills,
                "job_requirements", jobRequirements,
                "resume_experience", resumeExperience != null ? resumeExperience : 0,
                "required_experience", requiredExperience != null ? requiredExperience : 0
            );

            HttpEntity<Map<String, Object>> requestEntity = new HttpEntity<>(requestBody, headers);

            String url = aiServiceUrl + "/match-job";
            log.info("Calling AI service for job matching at: {}", url);
            
            ResponseEntity<Map> response = restTemplate.postForEntity(url, requestEntity, Map.class);

            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                Map<String, Object> result = (Map<String, Object>) response.getBody().get("data");
                log.info("AI job matching successful: {}% match", result.get("overall_match"));
                return result;
            }

            log.warn("AI service returned non-OK status: {}", response.getStatusCode());
            return Map.of("overall_match", 0, "recommendations", List.of());
        } catch (Exception e) {
            log.error("Failed to match job with AI service", e);
            return Map.of("overall_match", 0, "recommendations", List.of(), "error", e.getMessage());
        }
    }

    /**
     * Check if AI service is available
     */
    public boolean isAvailable() {
        try {
            String url = aiServiceUrl + "/health";
            ResponseEntity<Map> response = restTemplate.getForEntity(url, Map.class);
            return response.getStatusCode() == HttpStatus.OK;
        } catch (Exception e) {
            log.warn("AI service is not available: {}", e.getMessage());
            return false;
        }
    }
}
