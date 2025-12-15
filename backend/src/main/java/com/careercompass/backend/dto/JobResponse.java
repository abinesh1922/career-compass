package com.careercompass.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

// Job Response DTO
@Data
@NoArgsConstructor
@AllArgsConstructor
public class JobResponse {
    private Long id;
    private String title;
    private String company;
    private String description;
    private String requiredSkills;
    private Integer experienceRequired;
    private String location;
    private String salaryRange;
    private String jobType;
    private String status;
    private Long createdBy;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private Double matchScore; // For AI recommendations

    public JobResponse(Long id, String title, String company, String description,
                       String requiredSkills, Integer experienceRequired, String location,
                       String salaryRange, String jobType, String status, Long createdBy,
                       LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.title = title;
        this.company = company;
        this.description = description;
        this.requiredSkills = requiredSkills;
        this.experienceRequired = experienceRequired;
        this.location = location;
        this.salaryRange = salaryRange;
        this.jobType = jobType;
        this.status = status;
        this.createdBy = createdBy;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }
}