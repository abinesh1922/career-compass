package com.careercompass.backend.service;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import lombok.extern.slf4j.Slf4j;
import okhttp3.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.*;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
public class GeminiService {

    @Value("${groq.api.key}")
    private String apiKey;

    @Value("${groq.api.url}")
    private String apiUrl;

    @Value("${groq.model}")
    private String model;

    private final OkHttpClient httpClient;
    private final Gson gson;

    public GeminiService() {
        this.httpClient = new OkHttpClient.Builder()
                .connectTimeout(30, TimeUnit.SECONDS)
                .readTimeout(30, TimeUnit.SECONDS)
                .writeTimeout(30, TimeUnit.SECONDS)
                .build();
        this.gson = new Gson();
    }

    /**
     * Extract skills from resume text using Groq API
     */
    public Map<String, Object> extractSkillsFromResume(String resumeText) {
        log.info("Extracting skills from resume using Groq API");

        String prompt = buildSkillExtractionPrompt(resumeText);

        try {
            String response = callGroqAPI(prompt);
            return parseSkillExtractionResponse(response);
        } catch (Exception e) {
            log.error("Failed to extract skills from resume", e);
            return Map.of(
                "skills", List.of(),
                "categorized_skills", Map.of(),
                "error", e.getMessage()
            );
        }
    }

    /**
     * Analyze skill gap between user skills and job requirements
     */
    public Map<String, Object> analyzeSkillGap(
            List<String> userSkills,
            String jobTitle,
            String jobDescription,
            String jobRequirements
    ) {
        log.info("Analyzing skill gap for job: {}", jobTitle);

        String prompt = buildSkillGapPrompt(userSkills, jobTitle, jobDescription, jobRequirements);

        try {
            String response = callGroqAPI(prompt);
            return parseSkillGapResponse(response);
        } catch (Exception e) {
            log.error("Failed to analyze skill gap", e);
            return Map.of(
                "matching_skills", List.of(),
                "missing_skills", List.of(),
                "match_percentage", 0,
                "recommendations", List.of(),
                "summary", "Error analyzing skill gap: " + e.getMessage()
            );
        }
    }

    /**
     * Build prompt for skill extraction
     */
    private String buildSkillExtractionPrompt(String resumeText) {
        return "You are an expert HR assistant. Analyze the following resume and extract technical skills.\n\n" +
                "Resume Text:\n" + resumeText + "\n\n" +
                "Return ONLY a valid JSON object with this exact structure (no markdown, no code blocks, just plain JSON):\n" +
                "{\n" +
                "  \"skills\": [\"skill1\", \"skill2\", ...],\n" +
                "  \"categorized_skills\": {\n" +
                "    \"Programming Languages\": [...],\n" +
                "    \"Web Technologies\": [...],\n" +
                "    \"Databases\": [...],\n" +
                "    \"Cloud & DevOps\": [...],\n" +
                "    \"Other\": [...]\n" +
                "  }\n" +
                "}\n\n" +
                "Only include technical skills explicitly mentioned. Be comprehensive but accurate.";
    }

    /**
     * Build prompt for skill gap analysis
     */
    private String buildSkillGapPrompt(
            List<String> userSkills,
            String jobTitle,
            String jobDescription,
            String jobRequirements
    ) {
        return "You are a career advisor. Compare the candidate's skills with this job opportunity.\n\n" +
                "Candidate Skills: " + String.join(", ", userSkills) + "\n\n" +
                "Job Title: " + jobTitle + "\n" +
                "Job Description: " + jobDescription + "\n" +
                "Required Skills: " + jobRequirements + "\n\n" +
                "Return ONLY a valid JSON object with this exact structure (no markdown, no code blocks, just plain JSON):\n" +
                "{\n" +
                "  \"matching_skills\": [...],\n" +
                "  \"missing_skills\": [...],\n" +
                "  \"match_percentage\": <number between 0-100>,\n" +
                "  \"recommendations\": [\"recommendation1\", ...],\n" +
                "  \"summary\": \"Brief assessment of fit and what to focus on\"\n" +
                "}\n\n" +
                "Be encouraging but honest. Suggest actionable steps to improve their match.";
    }

    /**
     * Call Groq API with a prompt (OpenAI-compatible format)
     */
    private String callGroqAPI(String prompt) throws IOException {
        // Build request body in OpenAI format
        JsonObject requestBody = new JsonObject();
        requestBody.addProperty("model", model);
        
        JsonArray messages = new JsonArray();
        JsonObject message = new JsonObject();
        message.addProperty("role", "user");
        message.addProperty("content", prompt);
        messages.add(message);
        requestBody.add("messages", messages);
        
        requestBody.addProperty("temperature", 0.2);
        requestBody.addProperty("max_tokens", 2000);

        RequestBody body = RequestBody.create(
                requestBody.toString(),
                MediaType.get("application/json; charset=utf-8")
        );

        Request request = new Request.Builder()
                .url(apiUrl)
                .addHeader("Authorization", "Bearer " + apiKey)
                .addHeader("Content-Type", "application/json")
                .post(body)
                .build();

        try (Response response = httpClient.newCall(request).execute()) {
            if (!response.isSuccessful()) {
                String errorBody = response.body() != null ? response.body().string() : "No error details";
                log.error("Groq API error: {} - {}", response.code(), errorBody);
                throw new IOException("Groq API request failed: " + response.code() + " " + errorBody);
            }

            String responseBody = response.body().string();
            log.debug("Groq API response: {}", responseBody);

            JsonObject jsonResponse = JsonParser.parseString(responseBody).getAsJsonObject();
            
            // Extract text from OpenAI-format response
            if (jsonResponse.has("choices")) {
                JsonArray choices = jsonResponse.getAsJsonArray("choices");
                if (choices.size() > 0) {
                    JsonObject choice = choices.get(0).getAsJsonObject();
                    JsonObject messageObj = choice.getAsJsonObject("message");
                    return messageObj.get("content").getAsString();
                }
            }

            throw new IOException("Invalid response structure from Groq API");
        }
    }

    /**
     * Parse skill extraction response
     */
    private Map<String, Object> parseSkillExtractionResponse(String response) {
        try {
            // Clean the response (remove markdown code blocks if present)
            String cleanedResponse = cleanJsonResponse(response);
            
            JsonObject json = JsonParser.parseString(cleanedResponse).getAsJsonObject();
            
            Map<String, Object> result = new HashMap<>();
            
            // Extract skills array
            if (json.has("skills")) {
                List<String> skills = new ArrayList<>();
                JsonArray skillsArray = json.getAsJsonArray("skills");
                skillsArray.forEach(skill -> skills.add(skill.getAsString()));
                result.put("skills", skills);
            } else {
                result.put("skills", List.of());
            }
            
            // Extract categorized skills
            if (json.has("categorized_skills")) {
                Map<String, List<String>> categorizedSkills = new HashMap<>();
                JsonObject categorized = json.getAsJsonObject("categorized_skills");
                
                categorized.entrySet().forEach(entry -> {
                    List<String> categorySkills = new ArrayList<>();
                    entry.getValue().getAsJsonArray().forEach(skill -> 
                        categorySkills.add(skill.getAsString())
                    );
                    categorizedSkills.put(entry.getKey(), categorySkills);
                });
                
                result.put("categorized_skills", categorizedSkills);
            } else {
                result.put("categorized_skills", Map.of());
            }
            
            log.info("Successfully parsed {} skills", ((List<?>) result.get("skills")).size());
            return result;
            
        } catch (Exception e) {
            log.error("Failed to parse skill extraction response", e);
            return Map.of(
                "skills", List.of(),
                "categorized_skills", Map.of(),
                "error", "Failed to parse response: " + e.getMessage()
            );
        }
    }

    /**
     * Parse skill gap analysis response
     */
    private Map<String, Object> parseSkillGapResponse(String response) {
        try {
            // Clean the response
            String cleanedResponse = cleanJsonResponse(response);
            
            JsonObject json = JsonParser.parseString(cleanedResponse).getAsJsonObject();
            
            Map<String, Object> result = new HashMap<>();
            
            // Extract matching skills
            if (json.has("matching_skills")) {
                List<String> matchingSkills = new ArrayList<>();
                JsonArray array = json.getAsJsonArray("matching_skills");
                array.forEach(skill -> matchingSkills.add(skill.getAsString()));
                result.put("matching_skills", matchingSkills);
            } else {
                result.put("matching_skills", List.of());
            }
            
            // Extract missing skills
            if (json.has("missing_skills")) {
                List<String> missingSkills = new ArrayList<>();
                JsonArray array = json.getAsJsonArray("missing_skills");
                array.forEach(skill -> missingSkills.add(skill.getAsString()));
                result.put("missing_skills", missingSkills);
            } else {
                result.put("missing_skills", List.of());
            }
            
            // Extract match percentage
            result.put("match_percentage", json.has("match_percentage") ? 
                json.get("match_percentage").getAsInt() : 0);
            
            // Extract recommendations
            if (json.has("recommendations")) {
                List<String> recommendations = new ArrayList<>();
                JsonArray array = json.getAsJsonArray("recommendations");
                array.forEach(rec -> recommendations.add(rec.getAsString()));
                result.put("recommendations", recommendations);
            } else {
                result.put("recommendations", List.of());
            }
            
            // Extract summary
            result.put("summary", json.has("summary") ? 
                json.get("summary").getAsString() : "");
            
            log.info("Skill gap analysis: {}% match", result.get("match_percentage"));
            return result;
            
        } catch (Exception e) {
            log.error("Failed to parse skill gap response", e);
            return Map.of(
                "matching_skills", List.of(),
                "missing_skills", List.of(),
                "match_percentage", 0,
                "recommendations", List.of(),
                "summary", "Error parsing response"  
            );
        }
    }

    /**
     * Clean JSON response (remove markdown code blocks if present)
     */
    private String cleanJsonResponse(String response) {
        // Remove ```json and ``` markers if present
        String cleaned = response.trim();
        if (cleaned.startsWith("```json")) {
            cleaned = cleaned.substring(7);
        } else if (cleaned.startsWith("```")) {
            cleaned = cleaned.substring(3);
        }
        if (cleaned.endsWith("```")) {
            cleaned = cleaned.substring(0, cleaned.length() - 3);
        }
        return cleaned.trim();
    }
}
