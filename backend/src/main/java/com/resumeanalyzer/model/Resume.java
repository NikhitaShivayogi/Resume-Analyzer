package com.resumeanalyzer.model;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "resumes")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Resume {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "file_name", nullable = false)
    private String fileName;

    @Column(name = "file_path", nullable = false)
    private String filePath;

    @Column(name = "file_type")
    private String fileType;

    @Column(name = "file_size")
    private Long fileSize;

    @Column(name = "extracted_text", columnDefinition = "LONGTEXT")
    private String extractedText;

    // Stored as comma-separated — no separate table needed
    @Column(name = "extracted_skills", columnDefinition = "TEXT")
    private String extractedSkillsCsv;

    @Column(name = "is_active")
    @Builder.Default
    private Boolean isActive = true;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    // Helper: get skills as List
    public List<String> getExtractedSkills() {
        if (extractedSkillsCsv == null || extractedSkillsCsv.isBlank()) return new ArrayList<>();
        return new ArrayList<>(List.of(extractedSkillsCsv.split(",")));
    }

    // Helper: set skills from List
    public void setExtractedSkills(List<String> skills) {
        this.extractedSkillsCsv = (skills == null || skills.isEmpty()) ? "" : String.join(",", skills);
    }
}
