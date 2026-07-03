package com.resumeanalyzer.service;

import com.resumeanalyzer.dto.JobDescriptionDto;
import com.resumeanalyzer.dto.JobDescriptionRequest;
import com.resumeanalyzer.exception.ResourceNotFoundException;
import com.resumeanalyzer.model.JobDescription;
import com.resumeanalyzer.model.User;
import com.resumeanalyzer.repository.JobDescriptionRepository;
import com.resumeanalyzer.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class JobDescriptionService {

    private final JobDescriptionRepository jobDescriptionRepository;
    private final UserRepository userRepository;
    private final SkillExtractionService skillExtractionService;
    private final FileExtractionService fileExtractionService;

    @Transactional
    public JobDescriptionDto saveJobDescription(JobDescriptionRequest request, String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        List<String> extractedSkills = skillExtractionService.extractSkills(request.getContent());
        List<String> keywords = extractKeywords(request.getContent());
        String experienceLevel = detectExperienceLevel(request.getContent());

        JobDescription jd = JobDescription.builder()
                .user(user)
                .jobTitle(request.getJobTitle())
                .companyName(request.getCompanyName())
                .content(request.getContent())
                .experienceLevel(experienceLevel)
                .build();
        jd.setRequiredSkills(extractedSkills);
        jd.setExtractedKeywords(keywords);

        JobDescription saved = jobDescriptionRepository.save(jd);
        log.info("Job description saved for user: {}, jdId: {}", userEmail, saved.getId());

        return mapToDto(saved);
    }

    @Transactional
    public JobDescriptionDto uploadJobDescription(MultipartFile file, String jobTitle,
                                                   String companyName, String userEmail) {
        String content = fileExtractionService.extractText(file);

        JobDescriptionRequest request = new JobDescriptionRequest();
        request.setJobTitle(jobTitle);
        request.setCompanyName(companyName);
        request.setContent(content);

        return saveJobDescription(request, userEmail);
    }

    public List<JobDescriptionDto> getUserJobDescriptions(String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        return jobDescriptionRepository.findByUserIdOrderByCreatedAtDesc(user.getId())
                .stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    public JobDescriptionDto getJobDescriptionById(Long jdId, String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        JobDescription jd = jobDescriptionRepository.findByIdAndUserId(jdId, user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Job description not found"));

        return mapToDto(jd);
    }

    @Transactional
    public void deleteJobDescription(Long jdId, String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        JobDescription jd = jobDescriptionRepository.findByIdAndUserId(jdId, user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Job description not found"));

        jobDescriptionRepository.delete(jd);
        log.info("Job description deleted: {}", jdId);
    }

    private List<String> extractKeywords(String content) {
        // Extract important non-skill keywords
        List<String> allKeywords = new java.util.ArrayList<>();
        String lowerContent = content.toLowerCase();

        List<String> importantTerms = List.of(
                "agile", "scrum", "kanban", "ci/cd", "devops", "cloud native",
                "distributed systems", "scalable", "high performance", "real-time",
                "api design", "system design", "problem solving", "communication",
                "leadership", "mentoring", "cross-functional", "startup", "enterprise",
                "b2b", "b2c", "saas", "paas", "iaas", "open source"
        );

        for (String term : importantTerms) {
            if (lowerContent.contains(term)) {
                allKeywords.add(term);
            }
        }

        return allKeywords;
    }

    private String detectExperienceLevel(String content) {
        String lowerContent = content.toLowerCase();

        if (lowerContent.contains("senior") || lowerContent.contains("lead") ||
            lowerContent.contains("principal") || lowerContent.contains("5+ years") ||
            lowerContent.contains("7+ years") || lowerContent.contains("10+ years")) {
            return "SENIOR";
        } else if (lowerContent.contains("mid") || lowerContent.contains("3+ years") ||
                   lowerContent.contains("4+ years") || lowerContent.contains("intermediate")) {
            return "MID";
        } else if (lowerContent.contains("junior") || lowerContent.contains("entry") ||
                   lowerContent.contains("fresher") || lowerContent.contains("0-2 years") ||
                   lowerContent.contains("1+ year")) {
            return "JUNIOR";
        } else if (lowerContent.contains("intern") || lowerContent.contains("trainee")) {
            return "INTERN";
        }

        return "MID"; // Default
    }

    private JobDescriptionDto mapToDto(JobDescription jd) {
        return JobDescriptionDto.builder()
                .id(jd.getId())
                .jobTitle(jd.getJobTitle())
                .companyName(jd.getCompanyName())
                .content(jd.getContent())
                .extractedKeywords(jd.getExtractedKeywords())
                .requiredSkills(jd.getRequiredSkills())
                .experienceLevel(jd.getExperienceLevel())
                .createdAt(jd.getCreatedAt())
                .build();
    }
}
