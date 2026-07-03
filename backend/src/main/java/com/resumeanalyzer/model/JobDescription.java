package com.resumeanalyzer.model;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "job_descriptions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class JobDescription {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "job_title")
    private String jobTitle;

    @Column(name = "company_name")
    private String companyName;

    @Column(name = "content", columnDefinition = "LONGTEXT", nullable = false)
    private String content;

    // Stored as comma-separated — no separate table needed
    @Column(name = "extracted_keywords", columnDefinition = "TEXT")
    private String extractedKeywordsCsv;

    @Column(name = "required_skills", columnDefinition = "TEXT")
    private String requiredSkillsCsv;

    @Column(name = "experience_level")
    private String experienceLevel;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    // Helpers
    public List<String> getExtractedKeywords() {
        if (extractedKeywordsCsv == null || extractedKeywordsCsv.isBlank()) return new ArrayList<>();
        return new ArrayList<>(List.of(extractedKeywordsCsv.split(",")));
    }

    public void setExtractedKeywords(List<String> keywords) {
        this.extractedKeywordsCsv = (keywords == null || keywords.isEmpty()) ? "" : String.join(",", keywords);
    }

    public List<String> getRequiredSkills() {
        if (requiredSkillsCsv == null || requiredSkillsCsv.isBlank()) return new ArrayList<>();
        return new ArrayList<>(List.of(requiredSkillsCsv.split(",")));
    }

    public void setRequiredSkills(List<String> skills) {
        this.requiredSkillsCsv = (skills == null || skills.isEmpty()) ? "" : String.join(",", skills);
    }
}
