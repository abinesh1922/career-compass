package com.careercompass.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
// AI Recommendation Request DTO
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RecommendationRequest {
    private String skills;
    private Integer experience;
    private Integer limit = 10;
}