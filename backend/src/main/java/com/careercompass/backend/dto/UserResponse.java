package com.careercompass.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

// User Response DTO
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserResponse {
    private Long id;
    private String name;
    private String email;
    private String skills;
    private Integer experience;
    private String role;
    private String resumePath;
    private List<String> extractedSkills;
    private Map<String, List<String>> categorizedSkills;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
