package com.careercompass.backend.controller;

import com.careercompass.backend.dto.ApiResponse;
import com.careercompass.backend.dto.JobResponse;
import com.careercompass.backend.dto.RecommendationRequest;
import com.careercompass.backend.security.CustomUserDetailsService;
import com.careercompass.backend.service.AIRecommendationService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/ai")
@RequiredArgsConstructor
public class AIRecommendationController {

    private final AIRecommendationService aiService;
    private final CustomUserDetailsService userDetailsService;

    @GetMapping("/recommendations")
    public ResponseEntity<ApiResponse> getRecommendations(
            @RequestParam(required = false, defaultValue = "10") Integer limit) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();
        Long userId = userDetailsService.loadUserEntityByEmail(email).getId();

        List<JobResponse> recommendations = aiService.getRecommendations(userId, limit);
        return ResponseEntity.ok(new ApiResponse(true,
                "Recommendations retrieved successfully", recommendations));
    }

    @PostMapping("/recommendations/custom")
    public ResponseEntity<ApiResponse> getCustomRecommendations(
            @RequestBody RecommendationRequest request) {
        List<JobResponse> recommendations = aiService.getRecommendationsBySkills(
                request.getSkills(),
                request.getExperience(),
                request.getLimit()
        );
        return ResponseEntity.ok(new ApiResponse(true,
                "Custom recommendations retrieved successfully", recommendations));
    }
}