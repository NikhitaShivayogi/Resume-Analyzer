package com.resumeanalyzer.controller;

import com.resumeanalyzer.dto.ApiResponse;
import com.resumeanalyzer.dto.JobDescriptionDto;
import com.resumeanalyzer.dto.JobDescriptionRequest;
import com.resumeanalyzer.service.JobDescriptionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/job-descriptions")
@RequiredArgsConstructor
@Tag(name = "Job Description", description = "Job description management")
@SecurityRequirement(name = "Bearer Authentication")
public class JobDescriptionController {

    private final JobDescriptionService jobDescriptionService;

    @PostMapping
    @Operation(summary = "Save a job description (paste text)")
    public ResponseEntity<ApiResponse<JobDescriptionDto>> saveJobDescription(
            @Valid @RequestBody JobDescriptionRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        JobDescriptionDto jd = jobDescriptionService.saveJobDescription(request, userDetails.getUsername());
        return ResponseEntity.ok(ApiResponse.success("Job description saved successfully", jd));
    }

    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Upload a job description file")
    public ResponseEntity<ApiResponse<JobDescriptionDto>> uploadJobDescription(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "jobTitle", required = false) String jobTitle,
            @RequestParam(value = "companyName", required = false) String companyName,
            @AuthenticationPrincipal UserDetails userDetails) {
        JobDescriptionDto jd = jobDescriptionService.uploadJobDescription(
                file, jobTitle, companyName, userDetails.getUsername());
        return ResponseEntity.ok(ApiResponse.success("Job description uploaded successfully", jd));
    }

    @GetMapping
    @Operation(summary = "Get all job descriptions for current user")
    public ResponseEntity<ApiResponse<List<JobDescriptionDto>>> getUserJobDescriptions(
            @AuthenticationPrincipal UserDetails userDetails) {
        List<JobDescriptionDto> jds = jobDescriptionService.getUserJobDescriptions(userDetails.getUsername());
        return ResponseEntity.ok(ApiResponse.success(jds));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a specific job description by ID")
    public ResponseEntity<ApiResponse<JobDescriptionDto>> getJobDescription(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {
        JobDescriptionDto jd = jobDescriptionService.getJobDescriptionById(id, userDetails.getUsername());
        return ResponseEntity.ok(ApiResponse.success(jd));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a job description")
    public ResponseEntity<ApiResponse<Void>> deleteJobDescription(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {
        jobDescriptionService.deleteJobDescription(id, userDetails.getUsername());
        return ResponseEntity.ok(ApiResponse.success("Job description deleted successfully", null));
    }
}
