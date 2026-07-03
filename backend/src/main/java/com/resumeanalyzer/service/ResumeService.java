package com.resumeanalyzer.service;

import com.resumeanalyzer.dto.ResumeDto;
import com.resumeanalyzer.exception.BadRequestException;
import com.resumeanalyzer.exception.ResourceNotFoundException;
import com.resumeanalyzer.model.Resume;
import com.resumeanalyzer.model.User;
import com.resumeanalyzer.repository.ResumeRepository;
import com.resumeanalyzer.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ResumeService {

    private final ResumeRepository resumeRepository;
    private final UserRepository userRepository;
    private final FileExtractionService fileExtractionService;
    private final SkillExtractionService skillExtractionService;

    @Value("${app.upload.dir}")
    private String uploadDir;

    @Transactional
    public ResumeDto uploadResume(MultipartFile file, String userEmail) {
        // Validate file
        if (file.isEmpty()) {
            throw new BadRequestException("File is empty");
        }

        String contentType = file.getContentType();
        if (!fileExtractionService.isSupportedFileType(contentType)) {
            throw new BadRequestException("Unsupported file type. Please upload PDF, DOCX, or TXT files.");
        }

        if (file.getSize() > 10 * 1024 * 1024) { // 10MB
            throw new BadRequestException("File size exceeds 10MB limit");
        }

        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        // Save file to disk
        String fileName = UUID.randomUUID() + "_" + file.getOriginalFilename();
        String filePath = saveFile(file, fileName);

        // Extract text
        String extractedText = fileExtractionService.extractText(file);

        // Extract skills from text
        List<String> extractedSkills = skillExtractionService.extractSkills(extractedText);

        Resume resume = Resume.builder()
                .user(user)
                .fileName(file.getOriginalFilename())
                .filePath(filePath)
                .fileType(contentType)
                .fileSize(file.getSize())
                .extractedText(extractedText)
                .isActive(true)
                .build();
        resume.setExtractedSkills(extractedSkills);

        Resume saved = resumeRepository.save(resume);
        log.info("Resume uploaded for user: {}, resumeId: {}", userEmail, saved.getId());

        return mapToDto(saved);
    }

    public List<ResumeDto> getUserResumes(String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        return resumeRepository.findByUserIdOrderByCreatedAtDesc(user.getId())
                .stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    public ResumeDto getResumeById(Long resumeId, String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Resume resume = resumeRepository.findByIdAndUserId(resumeId, user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Resume not found"));

        return mapToDto(resume);
    }

    @Transactional
    public void deleteResume(Long resumeId, String userEmail) {
        User user = userRepository.findByEmail(userEmail)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Resume resume = resumeRepository.findByIdAndUserId(resumeId, user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Resume not found"));

        // Delete file from disk
        try {
            Files.deleteIfExists(Paths.get(resume.getFilePath()));
        } catch (IOException e) {
            log.warn("Could not delete file: {}", resume.getFilePath());
        }

        resumeRepository.delete(resume);
        log.info("Resume deleted: {}", resumeId);
    }

    private String saveFile(MultipartFile file, String fileName) {
        try {
            Path uploadPath = Paths.get(uploadDir);
            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
            }

            Path filePath = uploadPath.resolve(fileName);
            Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);
            return filePath.toString();
        } catch (IOException e) {
            throw new RuntimeException("Failed to save file: " + e.getMessage(), e);
        }
    }

    private ResumeDto mapToDto(Resume resume) {
        String preview = resume.getExtractedText() != null && resume.getExtractedText().length() > 300
                ? resume.getExtractedText().substring(0, 300) + "..."
                : resume.getExtractedText();

        return ResumeDto.builder()
                .id(resume.getId())
                .fileName(resume.getFileName())
                .fileType(resume.getFileType())
                .fileSize(resume.getFileSize())
                .extractedSkills(resume.getExtractedSkills())
                .isActive(resume.getIsActive())
                .createdAt(resume.getCreatedAt())
                .extractedTextPreview(preview)
                .build();
    }
}
