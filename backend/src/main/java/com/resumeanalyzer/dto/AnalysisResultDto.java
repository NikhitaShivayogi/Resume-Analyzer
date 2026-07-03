package com.resumeanalyzer.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AnalysisResultDto {
    private Long id;

    // Resume & JD info
    private Long resumeId;
    private String resumeFileName;
    private Long jobDescriptionId;
    private String jobTitle;
    private String companyName;

    // Overall scores
    private Double overallScore;
    private Double matchPercentage;
    private Double atsScore;

    // Section-wise scores
    private SectionScores sectionScores;

    // Skills
    private List<String> matchedSkills;
    private List<String> missingSkills;

    // Feedback
    private List<String> strengths;
    private List<String> improvementSuggestions;
    private List<String> learningRecommendations;
    private List<String> atsSuggestions;

    // Job readiness
    private String shortlistProbability;
    private String readinessMessage;

    private LocalDateTime createdAt;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SectionScores {
        private Double keywordMatch;
        private Double skillsSection;
        private Double experience;
        private Double structure;
        private Double atsCompatibility;
        private Double grammar;
    }
}
