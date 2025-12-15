package com.careercompass.backend.dto;

import com.careercompass.backend.model.Job;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class JobMatchDto {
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
    private LocalDateTime createdAt;
    
    // Match information
    private Double matchScore;
    private Map<String, Object> matchBreakdown;

    /**
     * Create JobMatchDto from Job and match score
     */
    public static JobMatchDto fromJob(Job job, Double matchScore, Map<String, Object> breakdown) {
        JobMatchDto dto = new JobMatchDto();
        dto.setId(job.getId());
        dto.setTitle(job.getTitle());
        dto.setCompany(job.getCompany());
        dto.setDescription(job.getDescription());
        dto.setRequiredSkills(job.getRequiredSkills());
        dto.setExperienceRequired(job.getExperienceRequired());
        dto.setLocation(job.getLocation());
        dto.setSalaryRange(job.getSalaryRange());
        dto.setJobType(job.getJobType() != null ? job.getJobType().name() : null);
        dto.setStatus(job.getStatus() != null ? job.getStatus().name() : null);
        dto.setCreatedAt(job.getCreatedAt());
        dto.setMatchScore(matchScore);
        dto.setMatchBreakdown(breakdown);
        return dto;
    }

    /**
     * Create JobMatchDto from Job without match score (for non-authenticated requests)
     */
    public static JobMatchDto fromJob(Job job) {
        return fromJob(job, null, null);
    }
}
