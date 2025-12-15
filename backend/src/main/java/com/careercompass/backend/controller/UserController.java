package com.careercompass.backend.controller;

import com.careercompass.backend.dto.ApiResponse;
import com.careercompass.backend.dto.UserResponse;
import com.careercompass.backend.dto.UserUpdateRequest;
import com.careercompass.backend.security.CustomUserDetailsService;
import com.careercompass.backend.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;

import java.util.List;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
    private final CustomUserDetailsService userDetailsService;

    @GetMapping("/me")
    public ResponseEntity<ApiResponse> getCurrentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();
        
        UserResponse user = userService.getUserByEmail(email);
        return ResponseEntity.ok(new ApiResponse(true, "User profile retrieved successfully", user));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse> getUserById(@PathVariable Long id) {
        UserResponse user = userService.getUserById(id);
        return ResponseEntity.ok(new ApiResponse(true, "User retrieved successfully", user));
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse> getAllUsers() {
        List<UserResponse> users = userService.getAllUsers();
        return ResponseEntity.ok(new ApiResponse(true, "Users retrieved successfully", users));
    }

    @PutMapping("/me")
    public ResponseEntity<ApiResponse> updateCurrentUser(@Valid @RequestBody UserUpdateRequest request) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();
        Long userId = userDetailsService.loadUserEntityByEmail(email).getId();

        UserResponse updatedUser = userService.updateUser(userId, request);
        return ResponseEntity.ok(new ApiResponse(true, "User profile updated successfully", updatedUser));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse> updateUser(
            @PathVariable Long id,
            @Valid @RequestBody UserUpdateRequest request) {
        UserResponse updatedUser = userService.updateUser(id, request);
        return ResponseEntity.ok(new ApiResponse(true, "User updated successfully", updatedUser));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse> deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return ResponseEntity.ok(new ApiResponse(true, "User deleted successfully"));
    }

    // Profile Completion Endpoint
    
    @PutMapping("/me/complete-profile")
    public ResponseEntity<ApiResponse> completeProfile(@RequestBody UserUpdateRequest request) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();
        Long userId = userDetailsService.loadUserEntityByEmail(email).getId();

        UserResponse updatedUser = userService.completeUserProfile(userId, request);
        return ResponseEntity.ok(new ApiResponse(true, "Profile completed successfully", updatedUser));
    }

    // Resume Management Endpoints

    @PostMapping("/me/resume")
    public ResponseEntity<ApiResponse> uploadResume(@RequestParam("file") MultipartFile file) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();
        Long userId = userDetailsService.loadUserEntityByEmail(email).getId();

        UserResponse userResponse = userService.uploadResume(userId, file);
        return ResponseEntity.ok(new ApiResponse(true, "Resume uploaded successfully", userResponse));
    }

    @GetMapping("/me/resume")
    public ResponseEntity<Resource> downloadResume() {
        try {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            String email = auth.getName();
            Long userId = userDetailsService.loadUserEntityByEmail(email).getId();

            Resource resource = userService.downloadResume(userId);
            String filename = userDetailsService.loadUserEntityByEmail(email).getResumeFileName();

            return ResponseEntity.ok()
                    .contentType(MediaType.APPLICATION_OCTET_STREAM)
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                    .body(resource);
        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/me/resume")
    public ResponseEntity<ApiResponse> deleteResume() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();
        Long userId = userDetailsService.loadUserEntityByEmail(email).getId();

        userService.deleteResume(userId);
        return ResponseEntity.ok(new ApiResponse(true, "Resume deleted successfully"));
    }
}
