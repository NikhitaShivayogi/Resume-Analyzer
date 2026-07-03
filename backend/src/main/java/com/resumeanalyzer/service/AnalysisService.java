package com.resumeanalyzer.service;

import com.resumeanalyzer.dto.AnalysisRequest;
import com.resumeanalyzer.dto.AnalysisResultDto;
import com.resumeanalyzer.exception.BadRequestException;
import com.resumeanalyzer.exception.ResourceNotFoundException;
import com.resumeanalyzer.model.AnalysisResult;
import com.resumeanalyzer.model.JobDescription;
import com.resumeanalyzer.model.Resume;
import com.resumeanalyzer.model.User;
import com.resumeanalyzer.repository.AnalysisResultRepository;
import com.resumeanalyzer.repository.JobDescriptionRepository;
import com.resumeanalyzer.repository.ResumeRepository;
import com.resumeanalyzer.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class AnalysisService {

    private final AnalysisResultRepository analysisResultRepository;
    private final ResumeRepository resumeRepository;
    private final JobDescriptionRepository jobDescriptionRepository;
    private final UserRepository userRepository;
    private final ResumeAnalysisEngine analysisEngine;

    @Transactional
    public AnalysisResultDto analyzeResume(AnalysisRequest request, String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Resume resume = resumeRepository.findByIdAndUserId(request.getResumeId(), user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Resume not found"));

        JobDescription jd = jobDescriptionRepository.findByIdAndUserId(request.getJobDescriptionId(), user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Job description not found"));

        if (resume.getExtractedText() == null || resume.getExtractedText().isBlank()) {
            throw new BadRequestException("Resume text could not be extracted. Please re-upload your resume.");
        }

        log.info("Starting analysis for user: {}, resumeId: {}, jdId: {}",
                userEmail, resume.getId(), jd.getId());

        AnalysisResult result = analysisEngine.analyze(resume, jd);
        AnalysisResult saved = analysisResultRepository.save(result);

        log.info("Analysis completed. Score: {}, Match: {}%",
                saved.getOverallScore(), saved.getMatchPercentage());

        return mapToDto(saved);
    }

    public List<AnalysisResultDto> getUserAnalyses(String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        return analysisResultRepository.findByUserIdOrderByCreatedAtDesc(user.getId())
                .stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    public AnalysisResultDto getAnalysisById(Long analysisId, String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        AnalysisResult result = analysisResultRepository.findById(analysisId)
                .orElseThrow(() -> new ResourceNotFoundException("Analysis not found"));

        // Verify ownership
        if (!result.getResume().getUser().getId().equals(user.getId())) {
            throw new BadRequestException("Access denied");
        }

        return mapToDto(result);
    }

    public List<AnalysisResultDto> getResumeAnalyses(Long resumeId, String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        resumeRepository.findByIdAndUserId(resumeId, user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Resume not found"));

        return analysisResultRepository.findByResumeIdOrderByCreatedAtDesc(resumeId)
                .stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    public DashboardStats getDashboardStats(String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        long totalAnalyses = analysisResultRepository.countByUserId(user.getId());
        long totalResumes = resumeRepository.countByUserId(user.getId());
        long totalJds = jobDescriptionRepository.countByUserId(user.getId());
        Double avgScore = analysisResultRepository.getAverageScoreByUserId(user.getId());

        List<AnalysisResult> recentAnalyses = analysisResultRepository
                .findByUserIdOrderByCreatedAtDesc(user.getId());

        List<AnalysisResultDto> recentDtos = recentAnalyses.stream()
                .limit(5)
                .map(this::mapToDto)
                .collect(Collectors.toList());

        return new DashboardStats(totalAnalyses, totalResumes, totalJds,
                avgScore != null ? Math.round(avgScore * 10.0) / 10.0 : 0.0,
                recentDtos);
    }

    private AnalysisResultDto mapToDto(AnalysisResult result) {
        return AnalysisResultDto.builder()
                .id(result.getId())
                .resumeId(result.getResume().getId())
                .resumeFileName(result.getResume().getFileName())
                .jobDescriptionId(result.getJobDescription().getId())
                .jobTitle(result.getJobDescription().getJobTitle())
                .companyName(result.getJobDescription().getCompanyName())
                .overallScore(result.getOverallScore())
                .matchPercentage(result.getMatchPercentage())
                .atsScore(result.getAtsScore())
                .sectionScores(AnalysisResultDto.SectionScores.builder()
                        .keywordMatch(result.getKeywordMatchScore())
                        .skillsSection(result.getSkillsSectionScore())
                        .experience(result.getExperienceScore())
                        .structure(result.getStructureScore())
                        .atsCompatibility(result.getAtsCompatibilityScore())
                        .grammar(result.getGrammarScore())
                        .build())
                .matchedSkills(result.getMatchedSkills())
                .missingSkills(result.getMissingSkills())
                .strengths(result.getStrengths())
                .improvementSuggestions(result.getImprovementSuggestions())
                .learningRecommendations(result.getLearningRecommendations())
                .atsSuggestions(result.getAtsSuggestions())
                .shortlistProbability(result.getShortlistProbability())
                .readinessMessage(result.getReadinessMessage())
                .createdAt(result.getCreatedAt())
                .build();
    }

    public record DashboardStats(
            long totalAnalyses,
            long totalResumes,
            long totalJobDescriptions,
            double averageScore,
            List<AnalysisResultDto> recentAnalyses
    ) {}
}
