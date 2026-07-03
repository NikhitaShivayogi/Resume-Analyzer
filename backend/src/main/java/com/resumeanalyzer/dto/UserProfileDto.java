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
public class UserProfileDto {
    private Long id;
    private String name;
    private String email;
    private String preferredJobRole;
    private List<String> skills;
    private String profileSummary;
    private String linkedinUrl;
    private String githubUrl;
    private LocalDateTime createdAt;
    private int totalAnalyses;
    private int totalResumes;
}
