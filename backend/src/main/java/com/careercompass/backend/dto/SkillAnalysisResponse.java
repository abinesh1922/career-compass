package com.careercompass.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SkillAnalysisResponse {
    private List<String> matchingSkills;
    private List<String> missingSkills;
    private Integer matchPercentage;
    private List<String> recommendations;
    private String summary;
}
