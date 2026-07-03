package com.resumeanalyzer.controller;

import com.resumeanalyzer.dto.ApiResponse;
import com.resumeanalyzer.dto.ResumeDto;
import com.resumeanalyzer.service.ResumeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/resumes")
@RequiredArgsConstructor
@Tag(name = "Resume", description = "Resume upload and management")
@SecurityRequirement(name = "Bearer Authentication")
public class ResumeController {

    private final ResumeService resumeService;

    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Upload a resume (PDF/DOCX)")
    public ResponseEntity<ApiResponse<ResumeDto>> uploadResume(
            @RequestParam("file") MultipartFile file,
            @AuthenticationPrincipal UserDetails userDetails) {
        ResumeDto resume = resumeService.uploadResume(file, userDetails.getUsername());
        return ResponseEntity.ok(ApiResponse.success("Resume uploaded successfully", resume));
    }

    @GetMapping
    @Operation(summary = "Get all resumes for current user")
    public ResponseEntity<ApiResponse<List<ResumeDto>>> getUserResumes(
            @AuthenticationPrincipal UserDetails userDetails) {
        List<ResumeDto> resumes = resumeService.getUserResumes(userDetails.getUsername());
        return ResponseEntity.ok(ApiResponse.success(resumes));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a specific resume by ID")
    public ResponseEntity<ApiResponse<ResumeDto>> getResume(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {
        ResumeDto resume = resumeService.getResumeById(id, userDetails.getUsername());
        return ResponseEntity.ok(ApiResponse.success(resume));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a resume")
    public ResponseEntity<ApiResponse<Void>> deleteResume(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {
        resumeService.deleteResume(id, userDetails.getUsername());
        return ResponseEntity.ok(ApiResponse.success("Resume deleted successfully", null));
    }
}
