package com.careercompass.backend.service;

import com.careercompass.backend.dto.JobResponse;
import com.careercompass.backend.model.Job;
import com.careercompass.backend.model.User;
import com.careercompass.backend.repository.JobRepository;
import com.careercompass.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class AIRecommendationService {

    private final JobRepository jobRepository;
    private final UserRepository userRepository;

    public List<JobResponse> getRecommendations(Long userId, Integer limit) {
        log.info("Getting AI recommendations for user: {}", userId);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        List<Job> activeJobs = jobRepository.findAllActiveJobs();

        List<JobResponse> recommendations = activeJobs.stream()
                .map(job -> {
                    double matchScore = calculateMatchScore(user, job);
                    JobResponse response = mapToResponse(job);
                    response.setMatchScore(matchScore);
                    return response;
                })
                .filter(job -> job.getMatchScore() > 0)
                .sorted((j1, j2) -> Double.compare(j2.getMatchScore(), j1.getMatchScore()))
                .limit(limit != null ? limit : 10)
                .collect(Collectors.toList());

        log.info("Found {} recommendations for user {}", recommendations.size(), userId);
        return recommendations;
    }

    public List<JobResponse> getRecommendationsBySkills(String skills, Integer experience, Integer limit) {
        log.info("Getting AI recommendations for skills: {}", skills);

        List<Job> activeJobs = jobRepository.findAllActiveJobs();

        Set<String> userSkills = parseSkills(skills);

        List<JobResponse> recommendations = activeJobs.stream()
                .map(job -> {
                    double matchScore = calculateMatchScore(userSkills, experience != null ? experience : 0, job);
                    JobResponse response = mapToResponse(job);
                    response.setMatchScore(matchScore);
                    return response;
                })
                .filter(job -> job.getMatchScore() > 0)
                .sorted((j1, j2) -> Double.compare(j2.getMatchScore(), j1.getMatchScore()))
                .limit(limit != null ? limit : 10)
                .collect(Collectors.toList());

        log.info("Found {} recommendations", recommendations.size());
        return recommendations;
    }

    private double calculateMatchScore(User user, Job job) {
        Set<String> userSkills = parseSkills(user.getSkills());
        return calculateMatchScore(userSkills, user.getExperience(), job);
    }

    private double calculateMatchScore(Set<String> userSkills, Integer userExperience, Job job) {
        Set<String> requiredSkills = parseSkills(job.getRequiredSkills());

        if (requiredSkills.isEmpty()) {
            return 0.0;
        }

        // Calculate skill match using Jaccard similarity
        Set<String> intersection = new HashSet<>(userSkills);
        intersection.retainAll(requiredSkills);

        Set<String> union = new HashSet<>(userSkills);
        union.addAll(requiredSkills);

        double skillScore = union.isEmpty() ? 0.0 : (double) intersection.size() / union.size();

        // Calculate experience match
        double experienceScore = 1.0;
        if (job.getExperienceRequired() != null && userExperience != null) {
            int experienceDiff = Math.abs(userExperience - job.getExperienceRequired());
            experienceScore = Math.max(0, 1.0 - (experienceDiff * 0.1)); // Penalize 10% per year difference
        }

        // Weighted final score (70% skills, 30% experience)
        double finalScore = (skillScore * 0.7) + (experienceScore * 0.3);

        return Math.round(finalScore * 100.0) / 100.0; // Round to 2 decimal places
    }

    private Set<String> parseSkills(String skillsString) {
        if (skillsString == null || skillsString.trim().isEmpty()) {
            return new HashSet<>();
        }

        return Arrays.stream(skillsString.split("[,;|]"))
                .map(String::trim)
                .map(String::toLowerCase)
                .filter(s -> !s.isEmpty())
                .collect(Collectors.toSet());
    }

    private JobResponse mapToResponse(Job job) {
        return new JobResponse(
                job.getId(),
                job.getTitle(),
                job.getCompany(),
                job.getDescription(),
                job.getRequiredSkills(),
                job.getExperienceRequired(),
                job.getLocation(),
                job.getSalaryRange(),
                job.getJobType().name(),
                job.getStatus().name(),
                job.getCreatedBy(),
                job.getCreatedAt(),
                job.getUpdatedAt()
        );
    }
}