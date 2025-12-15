package com.careercompass.backend.service;

import com.careercompass.backend.dto.JobRequest;
import com.careercompass.backend.dto.JobResponse;
import com.careercompass.backend.exception.ResourceNotFoundException;
import com.careercompass.backend.model.Job;
import com.careercompass.backend.repository.JobRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class JobService {

    private final JobRepository jobRepository;

    @Transactional
    public JobResponse createJob(JobRequest request, Long createdBy) {
        log.info("Creating new job: {}", request.getTitle());

        Job job = new Job();
        job.setTitle(request.getTitle());
        job.setCompany(request.getCompany());
        job.setDescription(request.getDescription());
        job.setRequiredSkills(request.getRequiredSkills());
        job.setExperienceRequired(request.getExperienceRequired() != null ? request.getExperienceRequired() : 0);
        job.setLocation(request.getLocation());
        job.setSalaryRange(request.getSalaryRange());
        job.setJobType(Job.JobType.valueOf(request.getJobType() != null ? request.getJobType() : "FULL_TIME"));
        job.setStatus(Job.Status.ACTIVE);
        job.setCreatedBy(createdBy);

        Job savedJob = jobRepository.save(job);
        log.info("Job created successfully with id: {}", savedJob.getId());

        return mapToResponse(savedJob);
    }

    public JobResponse getJobById(Long id) {
        log.info("Fetching job with id: {}", id);
        Job job = jobRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Job not found with id: " + id));
        return mapToResponse(job);
    }

    public Job getJobEntityById(Long id) {
        return jobRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Job not found with id: " + id));
    }

    public List<JobResponse> getAllJobs() {
        log.info("Fetching all jobs");
        return jobRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public List<JobResponse> getActiveJobs() {
        log.info("Fetching active jobs");
        return jobRepository.findAllActiveJobs().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public List<JobResponse> getJobsByStatus(String status) {
        log.info("Fetching jobs with status: {}", status);
        Job.Status jobStatus = Job.Status.valueOf(status.toUpperCase());
        return jobRepository.findByStatus(jobStatus).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public List<JobResponse> searchJobs(String keyword) {
        log.info("Searching jobs with keyword: {}", keyword);
        return jobRepository.searchJobs(keyword).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public List<JobResponse> getJobsByCompany(String company) {
        log.info("Fetching jobs for company: {}", company);
        return jobRepository.findByCompany(company).stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public JobResponse updateJob(Long id, JobRequest request) {
        log.info("Updating job with id: {}", id);

        Job job = jobRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Job not found with id: " + id));

        if (request.getTitle() != null && !request.getTitle().isBlank()) {
            job.setTitle(request.getTitle());
        }

        if (request.getCompany() != null && !request.getCompany().isBlank()) {
            job.setCompany(request.getCompany());
        }

        if (request.getDescription() != null && !request.getDescription().isBlank()) {
            job.setDescription(request.getDescription());
        }

        if (request.getRequiredSkills() != null) {
            job.setRequiredSkills(request.getRequiredSkills());
        }

        if (request.getExperienceRequired() != null) {
            job.setExperienceRequired(request.getExperienceRequired());
        }

        if (request.getLocation() != null) {
            job.setLocation(request.getLocation());
        }

        if (request.getSalaryRange() != null) {
            job.setSalaryRange(request.getSalaryRange());
        }

        if (request.getJobType() != null && !request.getJobType().isBlank()) {
            job.setJobType(Job.JobType.valueOf(request.getJobType()));
        }

        if (request.getStatus() != null && !request.getStatus().isBlank()) {
            job.setStatus(Job.Status.valueOf(request.getStatus()));
        }

        Job updatedJob = jobRepository.save(job);
        log.info("Job updated successfully: {}", id);

        return mapToResponse(updatedJob);
    }

    @Transactional
    public void deleteJob(Long id) {
        log.info("Deleting job with id: {}", id);

        if (!jobRepository.existsById(id)) {
            throw new ResourceNotFoundException("Job not found with id: " + id);
        }

        jobRepository.deleteById(id);
        log.info("Job deleted successfully: {}", id);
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
