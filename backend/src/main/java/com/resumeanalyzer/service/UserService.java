package com.resumeanalyzer.service;

import com.resumeanalyzer.dto.UserProfileDto;
import com.resumeanalyzer.exception.ResourceNotFoundException;
import com.resumeanalyzer.model.User;
import com.resumeanalyzer.repository.AnalysisResultRepository;
import com.resumeanalyzer.repository.ResumeRepository;
import com.resumeanalyzer.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final ResumeRepository resumeRepository;
    private final AnalysisResultRepository analysisResultRepository;

    public UserProfileDto getUserProfile(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        long totalAnalyses = analysisResultRepository.countByUserId(user.getId());
        long totalResumes = resumeRepository.countByUserId(user.getId());

        return UserProfileDto.builder()
                .id(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .preferredJobRole(user.getPreferredJobRole())
                .skills(user.getSkills())
                .profileSummary(user.getProfileSummary())
                .linkedinUrl(user.getLinkedinUrl())
                .githubUrl(user.getGithubUrl())
                .createdAt(user.getCreatedAt())
                .totalAnalyses((int) totalAnalyses)
                .totalResumes((int) totalResumes)
                .build();
    }

    @Transactional
    public UserProfileDto updateProfile(String email, Map<String, Object> updates) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        if (updates.containsKey("name")) {
            user.setName((String) updates.get("name"));
        }
        if (updates.containsKey("preferredJobRole")) {
            user.setPreferredJobRole((String) updates.get("preferredJobRole"));
        }
        if (updates.containsKey("skills")) {
            Object skillsObj = updates.get("skills");
            if (skillsObj instanceof List<?> skillsList) {
                user.setSkills(skillsList.stream()
                        .filter(s -> s instanceof String)
                        .map(s -> (String) s)
                        .toList());
            }
        }
        if (updates.containsKey("profileSummary")) {
            user.setProfileSummary((String) updates.get("profileSummary"));
        }
        if (updates.containsKey("linkedinUrl")) {
            user.setLinkedinUrl((String) updates.get("linkedinUrl"));
        }
        if (updates.containsKey("githubUrl")) {
            user.setGithubUrl((String) updates.get("githubUrl"));
        }

        userRepository.save(user);
        return getUserProfile(email);
    }
}
