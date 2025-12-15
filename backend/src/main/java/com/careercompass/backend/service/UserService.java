package com.careercompass.backend.service;

import com.careercompass.backend.dto.UserResponse;
import com.careercompass.backend.dto.UserUpdateRequest;
import com.careercompass.backend.exception.ResourceNotFoundException;
import com.careercompass.backend.model.User;
import com.careercompass.backend.repository.UserRepository;
import com.google.gson.Gson;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.nio.file.Path;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final FileStorageService fileStorageService;
    private final GeminiService geminiService;
    private final ResumeParserService resumeParserService;
    private final Gson gson = new Gson();

    public UserResponse getUserById(Long id) {
        log.info("Fetching user with id: {}", id);
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));
        return mapToResponse(user);
    }

    public UserResponse getUserByEmail(String email) {
        log.info("Fetching user with email: {}", email);
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + email));
        return mapToResponse(user);
    }

    public List<UserResponse> getAllUsers() {
        log.info("Fetching all users");
        return userRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    public UserResponse updateUser(Long id, UserUpdateRequest request) {
        log.info("Updating user with id: {}", id);
        
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));

        if (request.getName() != null && !request.getName().isBlank()) {
            user.setName(request.getName());
        }

        if (request.getSkills() != null) {
            user.setSkills(request.getSkills());
        }

        if (request.getExperience() != null) {
            user.setExperience(request.getExperience());
        }

        if (request.getResumePath() != null) {
            user.setResumePath(request.getResumePath());
        }

        if (request.getPassword() != null && !request.getPassword().isBlank()) {
            user.setPassword(passwordEncoder.encode(request.getPassword()));
            log.info("Password updated for user: {}", id);
        }

        User updatedUser = userRepository.save(user);
        log.info("User updated successfully: {}", id);
        
        return mapToResponse(updatedUser);
    }

    @Transactional
    public void deleteUser(Long id) {
        log.info("Deleting user with id: {}", id);
        
        if (!userRepository.existsById(id)) {
            throw new ResourceNotFoundException("User not found with id: " + id);
        }

        userRepository.deleteById(id);
        log.info("User deleted successfully: {}", id);
    }

    // Complete user profile from setup wizard
    public UserResponse completeUserProfile(Long id, UserUpdateRequest request) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));

        // Update skills and experience if provided
        if (request.getSkills() != null && !request.getSkills().trim().isEmpty()) {
            user.setSkills(request.getSkills());
        }
        if (request.getExperience() != null) {
            user.setExperience(request.getExperience());
        }

        // Mark profile as completed
        user.setProfileCompleted(true);

        User updatedUser = userRepository.save(user);
        log.info("Profile completed for user {}", user.getEmail());
        return mapToResponse(updatedUser);
    }

    // Resume Management Methods

    @Transactional
    public UserResponse uploadResume(Long userId, MultipartFile file) {
        log.info("Uploading resume for user: {}", userId);
        
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));

        // Delete old resume if exists
        if (user.getResumePath() != null && !user.getResumePath().isEmpty()) {
            try {
                fileStorageService.deleteFile(user.getResumePath());
            } catch (Exception e) {
                log.warn("Failed to delete old resume: {}", user.getResumePath(), e);
            }
        }

        // Store new file
        String filePath = fileStorageService.storeFile(file, userId);
        user.setResumePath(filePath);
        user.setResumeFileName(file.getOriginalFilename());

        // Extract skills from resume using Gemini API
        try {
            log.info("Extracting text from resume...");
            String resumeText = resumeParserService.extractTextFromResume(file);
            log.info("Extracted {} characters of text from resume", resumeText.length());
            
            log.info("Calling Gemini API for skill extraction...");
            Map<String, Object> skillsData = geminiService.extractSkillsFromResume(resumeText);
            log.info("Gemini API response received: {}", skillsData);
            
            // Extract skills list and convert to JSON
            @SuppressWarnings("unchecked")
            List<String> skills = (List<String>) skillsData.get("skills");
            if (skills != null && !skills.isEmpty()) {
                user.setExtractedSkills(gson.toJson(skills));
                log.info("Extracted {} skills from resume: {}", skills.size(), skills);
            } else {
                log.warn("No skills found in Gemini response");
            }
        } catch (Exception e) {
            log.error("=== GEMINI API ERROR ===");
            log.error("Error type: {}", e.getClass().getName());
            log.error("Error message: {}", e.getMessage());
            log.error("Full stack trace:", e);
            log.error("========================");
            // Continue without skill extraction - don't fail the upload
        }

        User updatedUser = userRepository.save(user);
        log.info("Resume uploaded successfully for user: {}", userId);
        
        return mapToResponse(updatedUser);
    }

    public Resource downloadResume(Long userId) {
        log.info("Downloading resume for user: {}", userId);
        
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));

        if (user.getResumePath() == null || user.getResumePath().isEmpty()) {
            throw new ResourceNotFoundException("Resume not found for user: " + userId);
        }

        try {
            Path filePath = fileStorageService.getFilePath(user.getResumePath());
            Resource resource = new UrlResource(filePath.toUri());
            
            if (resource.exists() && resource.isReadable()) {
                return resource;
            } else {
                throw new ResourceNotFoundException("Resume file not found or not readable");
            }
        } catch (Exception e) {
            log.error("Failed to download resume for user: {}", userId, e);
            throw new RuntimeException("Failed to download resume", e);
        }
    }

    @Transactional
    public void deleteResume(Long userId) {
        log.info("Deleting resume for user: {}", userId);
        
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));

        if (user.getResumePath() != null && !user.getResumePath().isEmpty()) {
            try {
                fileStorageService.deleteFile(user.getResumePath());
            } catch (Exception e) {
                log.warn("Failed to delete resume file: {}", user.getResumePath(), e);
            }
            
            user.setResumePath(null);
            user.setResumeFileName(null);
            userRepository.save(user);
            log.info("Resume deleted successfully for user: {}", userId);
        }
    }

    private UserResponse mapToResponse(User user) {
        // Parse extracted skills from JSON
        List<String> extractedSkills = null;
        Map<String, List<String>> categorizedSkills = null;
        
        if (user.getExtractedSkills() != null && !user.getExtractedSkills().isEmpty()) {
            try {
                @SuppressWarnings("unchecked")
                List<String> skills = gson.fromJson(user.getExtractedSkills(), List.class);
                extractedSkills = skills;
                
                // Categorize skills for display
                categorizedSkills = categorizeSkills(skills);
            } catch (Exception e) {
                log.warn("Failed to parse extracted skills for user: {}", user.getId(), e);
            }
        }
        
        UserResponse response = new UserResponse(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getSkills(),
                user.getExperience(),
                user.getRole().name(),
                user.getResumePath(),
                extractedSkills,
                categorizedSkills,
                user.getCreatedAt(),
                user.getUpdatedAt()
        );
        
        return response;
    }
    
    /**
     * Simple skill categorization for display
     */
    private Map<String, List<String>> categorizeSkills(List<String> skills) {
        Map<String, List<String>> categorized = new HashMap<>();
        
        List<String> programmingLanguages = Arrays.asList(
            "java", "python", "javascript", "typescript", "c++", "c#", "php", "ruby",
            "go", "rust", "swift", "kotlin", "scala", "r"
        );
        List<String> webTech = Arrays.asList(
            "html", "css", "react", "angular", "vue", "node.js", "express",
            "spring boot", "spring", "django", "flask", "next.js"
        );
        List<String> databases = Arrays.asList(
            "sql", "mysql", "postgresql", "mongodb", "redis", "elasticsearch",
            "oracle", "sql server", "firebase"
        );
        List<String> cloudDevOps = Arrays.asList(
            "aws", "azure", "gcp", "docker", "kubernetes", "jenkins", "git",
            "ci/cd", "terraform", "ansible", "linux"
        );
        
        List<String> progLangFound = new ArrayList<>();
        List<String> webTechFound = new ArrayList<>();
        List<String> dbFound = new ArrayList<>();
        List<String> cloudFound = new ArrayList<>();
        List<String> otherFound = new ArrayList<>();
        
        for (String skill : skills) {
            String skillLower = skill.toLowerCase();
            if (programmingLanguages.contains(skillLower)) {
                progLangFound.add(skill);
            } else if (webTech.contains(skillLower)) {
                webTechFound.add(skill);
            } else if (databases.contains(skillLower)) {
                dbFound.add(skill);
            } else if (cloudDevOps.contains(skillLower)) {
                cloudFound.add(skill);
            } else {
                otherFound.add(skill);
            }
        }
        
        if (!progLangFound.isEmpty()) categorized.put("Programming Languages", progLangFound);
        if (!webTechFound.isEmpty()) categorized.put("Web Technologies", webTechFound);
        if (!dbFound.isEmpty()) categorized.put("Databases", dbFound);
        if (!cloudFound.isEmpty()) categorized.put("Cloud & DevOps", cloudFound);
        if (!otherFound.isEmpty()) categorized.put("Other", otherFound);
        
        return categorized;
    }
}
