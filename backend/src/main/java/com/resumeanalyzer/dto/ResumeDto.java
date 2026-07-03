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
public class ResumeDto {
    private Long id;
    private String fileName;
    private String fileType;
    private Long fileSize;
    private List<String> extractedSkills;
    private Boolean isActive;
    private LocalDateTime createdAt;
    private String extractedTextPreview;
}
