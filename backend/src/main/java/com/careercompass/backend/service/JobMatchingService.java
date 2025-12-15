package com.careercompass.backend.service;

import com.careercompass.backend.model.Job;
import com.careercompass.backend.model.User;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class JobMatchingService {

    private final ResumeExtractionService resumeExtractionService;

    // Match algorithm weights
    private static final double SKILLS_WEIGHT = 0.6;      // 60%
    private static final double EXPERIENCE_WEIGHT = 0.3;   // 30%
    private static final double OTHER_WEIGHT = 0.1;        // 10%

    /**
     * Calculate job match score for a user
     * Returns a score from 0-100
     */
    public double calculateMatchScore(User user, Job job) {
        double skillsScore = calculateSkillsMatch(user, job);
        double experienceScore = calculateExperienceMatch(user, job);
        double otherScore = calculateOtherFactors(user, job);

        double totalScore = (skillsScore * SKILLS_WEIGHT) +
                           (experienceScore * EXPERIENCE_WEIGHT) +
                           (otherScore * OTHER_WEIGHT);

        log.debug("Match score for user {} and job {}: {}", 
                 user.getId(), job.getId(), totalScore);

        return Math.round(totalScore * 100.0) / 100.0; // Round to 2 decimal places
    }

    /**
     * Calculate skills match score with resume keyword extraction
     */
    private double calculateSkillsMatch(User user, Job job) {
        Set<String> userSkills = new HashSet<>();
        
        // Add skills from user profile
        if (user.getSkills() != null && !user.getSkills().isEmpty()) {
            String[] profileSkills = user.getSkills().toLowerCase().split(",");
            for (String skill : profileSkills) {
                userSkills.add(skill.trim());
            }
        }

        // Extract skills from resume if available
        if (user.getResumePath() != null && !user.getResumePath().isEmpty()) {
            try {
                String resumeText = resumeExtractionService.extractTextFromResume(user.getResumePath());
                Set<String> resumeSkills = resumeExtractionService.extractSkills(resumeText);
                // Normalize and add resume skills
                resumeSkills.forEach(skill -> userSkills.add(skill.toLowerCase()));
            } catch (Exception e) {
                log.warn("Failed to extract skills from resume for user {}", user.getId(), e);
            }
        }

        // Get required skills from job
        Set<String> requiredSkills = new HashSet<>();
        if (job.getRequiredSkills() != null && !job.getRequiredSkills().isEmpty()) {
            String[] jobSkills = job.getRequiredSkills().toLowerCase().split(",");
            for (String skill : jobSkills) {
                requiredSkills.add(skill.trim());
            }
        }

        if (requiredSkills.isEmpty()) {
            return 100.0; // No requirements = perfect match
        }

        // Calculate match percentage
        long matchingSkills = requiredSkills.stream()
                .filter(userSkills::contains)
                .count();

        double score = (matchingSkills * 100.0) / requiredSkills.size();
        log.debug("Skills match: {}/{} = {}%", matchingSkills, requiredSkills.size(), score);
        
        return score;
    }

    /**
     * Calculate experience match score
     */
    private double calculateExperienceMatch(User user, Job job) {
        Integer userExperience = user.getExperience() != null ? user.getExperience() : 0;
        Integer requiredExperience = job.getExperienceRequired() != null ? job.getExperienceRequired() : 0;

        // Try to extract experience from resume if not in profile
        if (userExperience == 0 && user.getResumePath() != null) {
            try {
                String resumeText = resumeExtractionService.extractTextFromResume(user.getResumePath());
                Integer extractedExp = resumeExtractionService.extractExperience(resumeText);
                if (extractedExp != null) {
                    userExperience = extractedExp;
                }
            } catch (Exception e) {
                log.warn("Failed to extract experience from resume for user {}", user.getId(), e);
            }
        }

        if (requiredExperience == 0) {
            return 100.0; // No experience required = perfect match
        }

        // Calculate score based on experience gap
        if (userExperience >= requiredExperience) {
            // User meets or exceeds requirement
            // Slight penalty if overqualified (more than 2x required)
            if (userExperience > requiredExperience * 2) {
                return 90.0;
            }
            return 100.0;
        } else {
            // User has less experience than required
            // Linear decrease in score
            double score = (userExperience * 100.0) / requiredExperience;
            log.debug("Experience match: {} vs {} required = {}%", 
                     userExperience, requiredExperience, score);
            return Math.max(score, 0); // Ensure non-negative
        }
    }

    /**
     * Calculate other factors (education, certifications, etc.)
     * Currently returns a base score, can be enhanced later
     */
    private double calculateOtherFactors(User user, Job job) {
        // Base score for having a resume
        double score = 50.0;

        // Bonus for having a resume uploaded
        if (user.getResumePath() != null && !user.getResumePath().isEmpty()) {
            score += 50.0;
        }

        return score;
    }

    /**
     * Get detailed match breakdown for display
     */
    public Map<String, Object> getMatchBreakdown(User user, Job job) {
        double skillsScore = calculateSkillsMatch(user, job);
        double experienceScore = calculateExperienceMatch(user, job);
        double otherScore = calculateOtherFactors(user, job);
        double totalScore = calculateMatchScore(user, job);

        Map<String, Object> breakdown = new LinkedHashMap<>();
        breakdown.put("totalScore", totalScore);
        breakdown.put("skillsScore", skillsScore);
        breakdown.put("experienceScore", experienceScore);
        breakdown.put("otherScore", otherScore);
        breakdown.put("weights", Map.of(
            "skills", SKILLS_WEIGHT * 100,
            "experience", EXPERIENCE_WEIGHT * 100,
            "other", OTHER_WEIGHT * 100
        ));

        return breakdown;
    }
}
