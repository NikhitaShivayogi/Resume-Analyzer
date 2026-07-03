package com.resumeanalyzer.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(nullable = false)
    private String name;

    @Email
    @NotBlank
    @Column(nullable = false, unique = true)
    private String email;

    @NotBlank
    @Column(nullable = false)
    private String password;

    @Column(name = "preferred_job_role")
    private String preferredJobRole;

    // Stored as comma-separated string — no separate table needed
    @Column(name = "skills", columnDefinition = "TEXT")
    private String skillsCsv;

    @Column(name = "profile_summary", columnDefinition = "TEXT")
    private String profileSummary;

    @Column(name = "linkedin_url")
    private String linkedinUrl;

    @Column(name = "github_url")
    private String githubUrl;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    // Helper: get skills as List
    public List<String> getSkills() {
        if (skillsCsv == null || skillsCsv.isBlank()) return new ArrayList<>();
        return new ArrayList<>(List.of(skillsCsv.split(",")));
    }

    // Helper: set skills from List
    public void setSkills(List<String> skills) {
        this.skillsCsv = (skills == null || skills.isEmpty()) ? "" : String.join(",", skills);
    }
}
