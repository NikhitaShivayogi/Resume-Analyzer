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
public class JobDescriptionDto {
    private Long id;
    private String jobTitle;
    private String companyName;
    private String content;
    private List<String> extractedKeywords;
    private List<String> requiredSkills;
    private String experienceLevel;
    private LocalDateTime createdAt;
}
