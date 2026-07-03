package com.resumeanalyzer.controller;

import com.resumeanalyzer.dto.AnalysisRequest;
import com.resumeanalyzer.dto.AnalysisResultDto;
import com.resumeanalyzer.dto.ApiResponse;
import com.resumeanalyzer.service.AnalysisService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/analysis")
@RequiredArgsConstructor
@Tag(name = "Analysis", description = "Resume vs JD analysis engine")
@SecurityRequirement(name = "Bearer Authentication")
public class AnalysisController {

    private final AnalysisService analysisService;

    @PostMapping("/analyze")
    @Operation(summary = "Analyze resume against a job description")
    public ResponseEntity<ApiResponse<AnalysisResultDto>> analyzeResume(
            @Valid @RequestBody AnalysisRequest request,
            @AuthenticationPrincipal UserDetails userDetails) {
        AnalysisResultDto result = analysisService.analyzeResume(request, userDetails.getUsername());
        return ResponseEntity.ok(ApiResponse.success("Analysis completed successfully", result));
    }

    @GetMapping
    @Operation(summary = "Get all analyses for current user")
    public ResponseEntity<ApiResponse<List<AnalysisResultDto>>> getUserAnalyses(
            @AuthenticationPrincipal UserDetails userDetails) {
        List<AnalysisResultDto> analyses = analysisService.getUserAnalyses(userDetails.getUsername());
        return ResponseEntity.ok(ApiResponse.success(analyses));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a specific analysis result")
    public ResponseEntity<ApiResponse<AnalysisResultDto>> getAnalysis(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails userDetails) {
        AnalysisResultDto result = analysisService.getAnalysisById(id, userDetails.getUsername());
        return ResponseEntity.ok(ApiResponse.success(result));
    }

    @GetMapping("/resume/{resumeId}")
    @Operation(summary = "Get all analyses for a specific resume")
    public ResponseEntity<ApiResponse<List<AnalysisResultDto>>> getResumeAnalyses(
            @PathVariable Long resumeId,
            @AuthenticationPrincipal UserDetails userDetails) {
        List<AnalysisResultDto> analyses = analysisService.getResumeAnalyses(resumeId, userDetails.getUsername());
        return ResponseEntity.ok(ApiResponse.success(analyses));
    }

    @GetMapping("/dashboard")
    @Operation(summary = "Get dashboard statistics")
    public ResponseEntity<ApiResponse<AnalysisService.DashboardStats>> getDashboard(
            @AuthenticationPrincipal UserDetails userDetails) {
        AnalysisService.DashboardStats stats = analysisService.getDashboardStats(userDetails.getUsername());
        return ResponseEntity.ok(ApiResponse.success(stats));
    }
}
