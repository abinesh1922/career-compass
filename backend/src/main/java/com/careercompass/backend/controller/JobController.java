package com.careercompass.backend.controller;

import com.careercompass.backend.dto.ApiResponse;
import com.careercompass.backend.dto.JobMatchDto;
import com.careercompass.backend.dto.JobRequest;
import com.careercompass.backend.dto.JobResponse;
import com.careercompass.backend.dto.SkillAnalysisResponse;
import com.careercompass.backend.model.Job;
import com.careercompass.backend.model.User;
import com.careercompass.backend.security.CustomUserDetailsService;
import com.careercompass.backend.service.GeminiService;
import com.careercompass.backend.service.JobMatchingService;
import com.careercompass.backend.service.JobService;
import com.google.gson.Gson;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/jobs")
@RequiredArgsConstructor
public class JobController {

    private final JobService jobService;
    private final CustomUserDetailsService userDetailsService;
    private final JobMatchingService jobMatchingService;
    private final GeminiService geminiService;
    private final Gson gson = new Gson();

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse> createJob(@Valid @RequestBody JobRequest request) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();
        Long userId = userDetailsService.loadUserEntityByEmail(email).getId();

        JobResponse job = jobService.createJob(request, userId);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ApiResponse(true, "Job created successfully", job));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse> getJobById(@PathVariable Long id) {
        JobResponse job = jobService.getJobById(id);
        return ResponseEntity.ok(new ApiResponse(true, "Job retrieved successfully", job));
    }

    @GetMapping
    public ResponseEntity<ApiResponse> getAllJobs(
            @RequestParam(required = false, defaultValue = "false") Boolean includeMatch,
            @RequestParam(required = false) String sortBy) {
        
        List<JobResponse> jobs = jobService.getAllJobs();
        
        // If user is authenticated and wants match scores
        if (includeMatch && SecurityContextHolder.getContext().getAuthentication() != null) {
            try {
                Authentication auth = SecurityContextHolder.getContext().getAuthentication();
                if (auth != null && auth.isAuthenticated() && !"anonymousUser".equals(auth.getPrincipal())) {
                    String email = auth.getName();
                    User user = userDetailsService.loadUserEntityByEmail(email);
                    
                    // Convert to JobMatchDto with match scores
                    List<JobMatchDto> jobMatches = jobs.stream()
                            .map(jobResponse -> jobService.getJobEntityById(jobResponse.getId()))
                            .map(job -> {
                                double matchScore = jobMatchingService.calculateMatchScore(user, job);
                                Map<String, Object> breakdown = jobMatchingService.getMatchBreakdown(user, job);
                                return JobMatchDto.fromJob(job, matchScore, breakdown);
                            })
                            .collect(Collectors.toList());
                    
                    // Sort by match if requested
                    if ("match".equalsIgnoreCase(sortBy)) {
                        jobMatches.sort(Comparator.comparing(JobMatchDto::getMatchScore).reversed());
                    }
                    
                    return ResponseEntity.ok(new ApiResponse(true, "Jobs with match scores retrieved successfully", jobMatches));
                }
            } catch (Exception e) {
                // If error, fall back to regular jobs
            }
        }
        
        return ResponseEntity.ok(new ApiResponse(true, "Jobs retrieved successfully", jobs));
    }

    @GetMapping("/active")
    public ResponseEntity<ApiResponse> getActiveJobs() {
        List<JobResponse> jobs = jobService.getActiveJobs();
        return ResponseEntity.ok(new ApiResponse(true, "Active jobs retrieved successfully", jobs));
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<ApiResponse> getJobsByStatus(@PathVariable String status) {
        List<JobResponse> jobs = jobService.getJobsByStatus(status);
        return ResponseEntity.ok(new ApiResponse(true, "Jobs retrieved successfully", jobs));
    }

    @GetMapping("/search")
    public ResponseEntity<ApiResponse> searchJobs(@RequestParam String keyword) {
        List<JobResponse> jobs = jobService.searchJobs(keyword);
        return ResponseEntity.ok(new ApiResponse(true, "Search results retrieved successfully", jobs));
    }

    @GetMapping("/company/{company}")
    public ResponseEntity<ApiResponse> getJobsByCompany(@PathVariable String company) {
        List<JobResponse> jobs = jobService.getJobsByCompany(company);
        return ResponseEntity.ok(new ApiResponse(true, "Jobs retrieved successfully", jobs));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse> updateJob(
            @PathVariable Long id,
            @Valid @RequestBody JobRequest request) {
        JobResponse updatedJob = jobService.updateJob(id, request);
        return ResponseEntity.ok(new ApiResponse(true, "Job updated successfully", updatedJob));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse> deleteJob(@PathVariable Long id) {
        jobService.deleteJob(id);
        return ResponseEntity.ok(new ApiResponse(true, "Job deleted successfully"));
    }

    /**
     * Analyze skill match between user's resume and job requirements using Gemini AI
     */
    @PostMapping("/{id}/analyze-match")
    public ResponseEntity<ApiResponse> analyzeJobMatch(@PathVariable Long id) {
        // Get authenticated user
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(auth.getPrincipal())) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new ApiResponse(false, "User must be authenticated"));
        }

        String email = auth.getName();
        User user = userDetailsService.loadUserEntityByEmail(email);

        // Check if user has uploaded resume and has extracted skills
        if (user.getExtractedSkills() == null || user.getExtractedSkills().isEmpty()) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse(false, "Please upload your resume first to analyze skill match"));
        }

        // Get job details
        Job job = jobService.getJobEntityById(id);

        // Parse user's skills from JSON
        @SuppressWarnings("unchecked")
        List<String> userSkills = gson.fromJson(user.getExtractedSkills(), List.class);

        // Call Gemini AI for skill gap analysis
        Map<String, Object> analysis = geminiService.analyzeSkillGap(
                userSkills,
                job.getTitle(),
                job.getDescription(),
                job.getRequiredSkills()
        );

        // Build response
        @SuppressWarnings("unchecked")
        SkillAnalysisResponse response = new SkillAnalysisResponse(
                (List<String>) analysis.get("matching_skills"),
                (List<String>) analysis.get("missing_skills"),
                (Integer) analysis.get("match_percentage"),
                (List<String>) analysis.get("recommendations"),
                (String) analysis.get("summary")
        );

        return ResponseEntity.ok(new ApiResponse(true, "Skill analysis completed", response));
    }
}
