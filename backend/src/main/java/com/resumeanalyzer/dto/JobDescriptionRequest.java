package com.resumeanalyzer.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class JobDescriptionRequest {

    private String jobTitle;
    private String companyName;

    @NotBlank(message = "Job description content is required")
    private String content;
}
