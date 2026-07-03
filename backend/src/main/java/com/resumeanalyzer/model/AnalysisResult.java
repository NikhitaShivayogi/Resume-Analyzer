package com.resumeanalyzer.model;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "analysis_results")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AnalysisResult {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "resume_id", nullable = false)
    private Resume resume;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "jd_id", nullable = false)
    private JobDescription jobDescription;

    // Scores
    @Column(name = "overall_score")
    private Double overallScore;

    @Column(name = "match_percentage")
    private Double matchPercentage;

    @Column(name = "ats_score")
    private Double atsScore;

    @Column(name = "keyword_match_score")
    private Double keywordMatchScore;

    @Column(name = "skills_section_score")
    private Double skillsSectionScore;

    @Column(name = "experience_score")
    private Double experienceScore;

    @Column(name = "structure_score")
    private Double structureScore;

    @Column(name = "ats_compatibility_score")
    private Double atsCompatibilityScore;

    @Column(name = "grammar_score")
    private Double grammarScore;

    // All list fields stored as pipe-separated TEXT — eliminates 6 join tables
    @Column(name = "matched_skills", columnDefinition = "TEXT")
    private String matchedSkillsCsv;

    @Column(name = "missing_skills", columnDefinition = "TEXT")
    private String missingSkillsCsv;

    @Column(name = "strengths", columnDefinition = "TEXT")
    private String strengthsCsv;

    @Column(name = "improvement_suggestions", columnDefinition = "TEXT")
    private String improvementSuggestionsCsv;

    @Column(name = "learning_recommendations", columnDefinition = "TEXT")
    private String learningRecommendationsCsv;

    @Column(name = "ats_suggestions", columnDefinition = "TEXT")
    private String atsSuggestionsCsv;

    @Column(name = "shortlist_probability")
    private String shortlistProbability;

    @Column(name = "readiness_message", columnDefinition = "TEXT")
    private String readinessMessage;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    // ── Helpers ──────────────────────────────────────────────────────────────

    private static final String SEP = "||";

    public List<String> getMatchedSkills() { return fromCsv(matchedSkillsCsv); }
    public void setMatchedSkills(List<String> v) { matchedSkillsCsv = toCsv(v); }

    public List<String> getMissingSkills() { return fromCsv(missingSkillsCsv); }
    public void setMissingSkills(List<String> v) { missingSkillsCsv = toCsv(v); }

    public List<String> getStrengths() { return fromCsv(strengthsCsv); }
    public void setStrengths(List<String> v) { strengthsCsv = toCsv(v); }

    public List<String> getImprovementSuggestions() { return fromCsv(improvementSuggestionsCsv); }
    public void setImprovementSuggestions(List<String> v) { improvementSuggestionsCsv = toCsv(v); }

    public List<String> getLearningRecommendations() { return fromCsv(learningRecommendationsCsv); }
    public void setLearningRecommendations(List<String> v) { learningRecommendationsCsv = toCsv(v); }

    public List<String> getAtsSuggestions() { return fromCsv(atsSuggestionsCsv); }
    public void setAtsSuggestions(List<String> v) { atsSuggestionsCsv = toCsv(v); }

    private List<String> fromCsv(String csv) {
        if (csv == null || csv.isBlank()) return new ArrayList<>();
        return new ArrayList<>(List.of(csv.split("\\|\\|")));
    }

    private String toCsv(List<String> list) {
        if (list == null || list.isEmpty()) return "";
        return String.join(SEP, list);
    }
}
