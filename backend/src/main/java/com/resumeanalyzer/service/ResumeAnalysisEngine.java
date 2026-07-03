package com.resumeanalyzer.service;

import com.resumeanalyzer.model.AnalysisResult;
import com.resumeanalyzer.model.JobDescription;
import com.resumeanalyzer.model.Resume;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ResumeAnalysisEngine {

    private final SkillExtractionService skillExtractionService;

    public AnalysisResult analyze(Resume resume, JobDescription jobDescription) {
        String resumeText = resume.getExtractedText() != null ? resume.getExtractedText().toLowerCase() : "";
        String jdText = jobDescription.getContent() != null ? jobDescription.getContent().toLowerCase() : "";

        // Extract skills from both
        List<String> resumeSkills = resume.getExtractedSkills().isEmpty()
                ? skillExtractionService.extractSkills(resumeText)
                : resume.getExtractedSkills();

        List<String> jdSkills = jobDescription.getRequiredSkills().isEmpty()
                ? skillExtractionService.extractSkills(jdText)
                : jobDescription.getRequiredSkills();

        // Core match data
        List<String> matchedSkills = skillExtractionService.findMatchedSkills(resumeSkills, jdSkills);
        List<String> missingSkills = skillExtractionService.findMissingSkills(resumeSkills, jdSkills);

        // Match percentage — purely based on skills overlap
        double matchPercentage = (jdSkills.isEmpty())
                ? 0.0
                : Math.round(((double) matchedSkills.size() / jdSkills.size()) * 1000.0) / 10.0;

        // --- Section scores — all anchored to actual match, not resume existence ---

        // 1. Keyword Match (30 pts): how many JD keywords appear in resume text
        double keywordMatchScore = calculateKeywordMatchScore(resumeText, jdText, matchedSkills, jdSkills);

        // 2. Skills Section (15 pts): only counts if resume has skills AND they match JD
        double skillsSectionScore = calculateSkillsSectionScore(resumeText, resumeSkills, matchedSkills, jdSkills);

        // 3. Experience/Projects (20 pts): weighted by how relevant experience is to JD
        double experienceScore = calculateExperienceScore(resumeText, jdText, matchedSkills);

        // 4. Resume Structure (15 pts): pure formatting check — independent of JD
        double structureScore = calculateStructureScore(resumeText);

        // 5. ATS Compatibility (10 pts): formatting + keyword density relative to JD
        double atsCompatibilityScore = calculateAtsCompatibilityScore(resumeText, jdText, matchedSkills, jdSkills);

        // 6. Grammar/Readability (10 pts): pure resume quality
        double grammarScore = calculateGrammarScore(resumeText);

        // Overall score — weighted sum
        double overallScore = (keywordMatchScore * 0.30)
                + (skillsSectionScore * 0.15)
                + (experienceScore * 0.20)
                + (structureScore * 0.15)
                + (atsCompatibilityScore * 0.10)
                + (grammarScore * 0.10);

        // If match % is 0, cap overall score at 20 (resume exists but irrelevant to JD)
        if (matchPercentage == 0.0 && !jdSkills.isEmpty()) {
            overallScore = Math.min(overallScore, 20.0);
        }

        // ATS score — blend of keyword density + formatting
        // ATS score must also reflect keyword match — if 0 match, ATS is low
        double atsScore = (atsCompatibilityScore * 0.50)
                + (keywordMatchScore * 0.30)
                + (structureScore * 0.20);

        // Cap ATS score when no keywords match
        if (matchPercentage == 0.0 && !jdSkills.isEmpty()) {
            atsScore = Math.min(atsScore, 15.0);
        }

        // Round all scores
        overallScore = round1(overallScore);
        atsScore = round1(atsScore);

        // Feedback
        List<String> strengths = generateStrengths(resumeText, matchedSkills, resumeSkills, matchPercentage);
        List<String> improvements = generateImprovements(resumeText, missingSkills, matchPercentage);
        List<String> learningRecs = generateLearningRecommendations(missingSkills);
        List<String> atsSuggestions = generateAtsSuggestions(resumeText, jdText, matchedSkills, jdSkills);

        String shortlistProbability = determineShortlistProbability(matchPercentage);
        String readinessMessage = generateReadinessMessage(matchPercentage, overallScore, missingSkills.size());

        log.info("Analysis done — match: {}%, overall: {}, ats: {}, matched: {}/{} skills",
                matchPercentage, overallScore, atsScore, matchedSkills.size(), jdSkills.size());

        AnalysisResult result = AnalysisResult.builder()
                .resume(resume)
                .jobDescription(jobDescription)
                .overallScore(overallScore)
                .matchPercentage(matchPercentage)
                .atsScore(atsScore)
                .keywordMatchScore(round1(keywordMatchScore))
                .skillsSectionScore(round1(skillsSectionScore))
                .experienceScore(round1(experienceScore))
                .structureScore(round1(structureScore))
                .atsCompatibilityScore(round1(atsCompatibilityScore))
                .grammarScore(round1(grammarScore))
                .shortlistProbability(shortlistProbability)
                .readinessMessage(readinessMessage)
                .build();

        result.setMatchedSkills(matchedSkills);
        result.setMissingSkills(missingSkills);
        result.setStrengths(strengths);
        result.setImprovementSuggestions(improvements);
        result.setLearningRecommendations(learningRecs);
        result.setAtsSuggestions(atsSuggestions);

        return result;
    }

    // ─── Scoring Methods ────────────────────────────────────────────────────────

    /**
     * Keyword Match Score (0–100).
     * Purely based on how many JD-required skills/keywords appear in the resume.
     * If JD has no detectable skills, falls back to general keyword overlap.
     */
    private double calculateKeywordMatchScore(String resumeText, String jdText,
                                               List<String> matchedSkills, List<String> jdSkills) {
        if (jdSkills.isEmpty()) {
            // Fallback: count common meaningful words
            return calculateTextOverlapScore(resumeText, jdText);
        }
        // Direct ratio: matched / required
        return ((double) matchedSkills.size() / jdSkills.size()) * 100.0;
    }

    /**
     * Skills Section Score (0–100).
     * Rewards having a skills section AND having relevant skills.
     * Zero if no JD skills matched, even if resume has many skills.
     */
    private double calculateSkillsSectionScore(String resumeText, List<String> resumeSkills,
                                                List<String> matchedSkills, List<String> jdSkills) {
        if (jdSkills.isEmpty() || matchedSkills.isEmpty()) return 0.0;

        double matchRatio = (double) matchedSkills.size() / jdSkills.size();

        // Bonus for having a dedicated skills section
        double sectionBonus = (resumeText.contains("skills") || resumeText.contains("technical skills")
                || resumeText.contains("core competencies")) ? 15.0 : 0.0;

        return Math.min(100.0, (matchRatio * 85.0) + sectionBonus);
    }

    /**
     * Experience Score (0–100).
     * Checks if experience/project content is relevant to the JD.
     * Uses matched skill density in experience sections.
     */
    private double calculateExperienceScore(String resumeText, String jdText, List<String> matchedSkills) {
        double score = 0.0;

        // Base: does resume have experience/project sections?
        boolean hasExperience = resumeText.contains("experience") || resumeText.contains("work history");
        boolean hasProjects = resumeText.contains("project");
        boolean hasEducation = resumeText.contains("education") || resumeText.contains("degree")
                || resumeText.contains("bachelor") || resumeText.contains("master");

        if (!hasExperience && !hasProjects) return 0.0; // No experience at all

        // How many matched skills appear in experience/project context?
        int relevantMentions = 0;
        for (String skill : matchedSkills) {
            if (resumeText.contains(skill.toLowerCase())) relevantMentions++;
        }

        if (matchedSkills.isEmpty()) {
            // Resume has experience but none relevant to JD
            score = hasExperience ? 10.0 : 0.0;
            score += hasProjects ? 5.0 : 0.0;
        } else {
            double relevanceRatio = (double) relevantMentions / matchedSkills.size();
            score = relevanceRatio * 70.0;
            if (hasExperience) score += 15.0;
            if (hasProjects) score += 10.0;
            if (hasEducation) score += 5.0;
        }

        // Bonus for quantifiable achievements
        if (resumeText.matches("(?s).*\\d+%.*") || resumeText.matches("(?s).*\\$\\d+.*")) {
            score = Math.min(100.0, score + 5.0);
        }

        return Math.min(100.0, score);
    }

    /**
     * Structure Score (0–100).
     * Pure resume formatting check — independent of JD.
     * Checks for essential sections, contact info, dates.
     */
    private double calculateStructureScore(String resumeText) {
        double score = 0.0;

        if (resumeText.contains("experience") || resumeText.contains("work")) score += 20.0;
        if (resumeText.contains("education")) score += 15.0;
        if (resumeText.contains("skills")) score += 15.0;
        if (resumeText.contains("project")) score += 15.0;
        if (resumeText.contains("summary") || resumeText.contains("objective")
                || resumeText.contains("profile")) score += 10.0;
        if (resumeText.contains("@")) score += 10.0; // email
        if (resumeText.matches("(?s).*\\b(19|20)\\d{2}\\b.*")) score += 10.0; // dates
        if (resumeText.contains("certification") || resumeText.contains("award")) score += 5.0;

        return Math.min(100.0, score);
    }

    /**
     * ATS Compatibility Score (0–100).
     * Starts at 0. Builds up based on:
     * - Keyword presence from JD
     * - Standard formatting signals
     * - No complex layout indicators
     */
    private double calculateAtsCompatibilityScore(String resumeText, String jdText,
                                                   List<String> matchedSkills, List<String> jdSkills) {
        double score = 0.0;

        // Keyword density: matched JD skills in resume (most important for ATS)
        if (!jdSkills.isEmpty()) {
            double keywordRatio = (double) matchedSkills.size() / jdSkills.size();
            score += keywordRatio * 50.0; // up to 50 pts from keyword match
        }

        // Standard section headers (ATS needs these to parse correctly)
        int sectionCount = 0;
        if (resumeText.contains("experience") || resumeText.contains("work history")) sectionCount++;
        if (resumeText.contains("education")) sectionCount++;
        if (resumeText.contains("skills")) sectionCount++;
        if (resumeText.contains("summary") || resumeText.contains("objective")) sectionCount++;
        score += sectionCount * 7.0; // up to 28 pts

        // Contact info parseable
        if (resumeText.contains("@")) score += 8.0;

        // Dates present (ATS needs them)
        if (resumeText.matches("(?s).*\\b(19|20)\\d{2}\\b.*")) score += 7.0;

        // Penalize complex formatting signals
        if (resumeText.contains("\t\t\t")) score -= 10.0;

        return Math.max(0.0, Math.min(100.0, score));
    }

    /**
     * Grammar/Readability Score (0–100).
     * Pure resume writing quality — independent of JD.
     */
    private double calculateGrammarScore(String resumeText) {
        if (resumeText.isBlank()) return 0.0;

        double score = 50.0; // neutral base

        // Good signals
        if (resumeText.contains("•") || resumeText.contains("-") || resumeText.contains("*")) score += 15.0;

        List<String> actionVerbs = List.of("developed", "built", "designed", "implemented", "led",
                "managed", "created", "improved", "optimized", "reduced", "increased",
                "delivered", "architected", "deployed", "integrated", "launched");
        long verbCount = actionVerbs.stream().filter(resumeText::contains).count();
        score += Math.min(20.0, verbCount * 3.0);

        // Bad signals
        if (resumeText.contains("responsible for")) score -= 8.0;
        if (resumeText.contains("duties included")) score -= 8.0;
        if (resumeText.contains("worked on")) score -= 5.0;

        // Too short
        int wordCount = resumeText.split("\\s+").length;
        if (wordCount < 150) score -= 20.0;
        else if (wordCount < 300) score -= 10.0;

        return Math.max(0.0, Math.min(100.0, score));
    }

    /**
     * Fallback text overlap when no skills detected in JD.
     */
    private double calculateTextOverlapScore(String resumeText, String jdText) {
        Set<String> jdWords = Arrays.stream(jdText.split("\\W+"))
                .filter(w -> w.length() > 4)
                .collect(Collectors.toSet());
        if (jdWords.isEmpty()) return 0.0;

        long matches = jdWords.stream().filter(resumeText::contains).count();
        return Math.min(100.0, ((double) matches / jdWords.size()) * 100.0);
    }

    // ─── Feedback Generation ────────────────────────────────────────────────────

    private List<String> generateStrengths(String resumeText, List<String> matchedSkills,
                                            List<String> allSkills, double matchPercentage) {
        List<String> strengths = new ArrayList<>();

        if (!matchedSkills.isEmpty()) {
            strengths.add("You have " + matchedSkills.size() + " matching skill(s): "
                    + String.join(", ", matchedSkills.subList(0, Math.min(5, matchedSkills.size()))));
        }
        if (matchPercentage >= 70) {
            strengths.add("Strong skill alignment with the job requirements (" + (int) matchPercentage + "% match)");
        }
        if (resumeText.contains("project")) {
            strengths.add("Practical project experience is present in your resume");
        }
        if (resumeText.matches("(?s).*\\d+%.*")) {
            strengths.add("Quantifiable achievements with measurable impact found");
        }
        if (resumeText.contains("certification") || resumeText.contains("certified")) {
            strengths.add("Professional certifications add credibility");
        }
        if (strengths.isEmpty()) {
            strengths.add("Resume has basic structure. Focus on adding relevant skills and projects.");
        }
        return strengths;
    }

    private List<String> generateImprovements(String resumeText, List<String> missingSkills,
                                               double matchPercentage) {
        List<String> improvements = new ArrayList<>();

        if (!missingSkills.isEmpty()) {
            improvements.add("Add these missing skills to your resume: "
                    + String.join(", ", missingSkills.subList(0, Math.min(6, missingSkills.size()))));
        }
        if (matchPercentage < 40) {
            improvements.add("Your resume has very low alignment with this job. Consider tailoring it specifically for this role.");
        }
        if (!resumeText.matches("(?s).*\\d+%.*") && !resumeText.matches("(?s).*\\$\\d+.*")) {
            improvements.add("Add quantifiable achievements (e.g., 'Improved performance by 40%', 'Reduced load time by 2s')");
        }
        if (!resumeText.contains("summary") && !resumeText.contains("objective")) {
            improvements.add("Add a professional summary tailored to this specific job role");
        }
        if (!resumeText.contains("project")) {
            improvements.add("Add a Projects section with work relevant to this job description");
        }
        if (resumeText.contains("responsible for") || resumeText.contains("duties included")) {
            improvements.add("Replace passive phrases like 'responsible for' with strong action verbs (Developed, Built, Led)");
        }
        if (!resumeText.contains("github") && !resumeText.contains("linkedin")) {
            improvements.add("Add your GitHub and LinkedIn profile links");
        }
        return improvements;
    }

    private List<String> generateLearningRecommendations(List<String> missingSkills) {
        List<String> recommendations = new ArrayList<>();

        if (missingSkills.isEmpty()) {
            recommendations.add("Great! You have all required skills. Focus on deepening expertise and building projects.");
            return recommendations;
        }

        recommendations.add("Priority skills to learn: "
                + String.join(", ", missingSkills.subList(0, Math.min(5, missingSkills.size()))));

        Map<String, List<String>> learningMap = skillExtractionService.getLearningRecommendations(missingSkills);
        for (Map.Entry<String, List<String>> entry : learningMap.entrySet()) {
            if (!entry.getValue().isEmpty()) {
                recommendations.add("Learn " + entry.getKey() + ": " + entry.getValue().get(0));
            }
        }

        if (missingSkills.size() > 3) {
            recommendations.add("Tip: Focus on top 3 missing skills first, then progressively add more");
            recommendations.add("Build a project that incorporates multiple missing skills to learn faster");
        }
        return recommendations;
    }

    private List<String> generateAtsSuggestions(String resumeText, String jdText,
                                                  List<String> matchedSkills, List<String> jdSkills) {
        List<String> suggestions = new ArrayList<>();

        if (matchedSkills.isEmpty() && !jdSkills.isEmpty()) {
            suggestions.add("CRITICAL: None of the required skills from the JD appear in your resume. Add them explicitly.");
        }

        List<String> missingFromAts = jdSkills.stream()
                .filter(s -> !matchedSkills.contains(s))
                .limit(5)
                .collect(Collectors.toList());
        if (!missingFromAts.isEmpty()) {
            suggestions.add("Add these JD keywords to pass ATS filters: " + String.join(", ", missingFromAts));
        }

        if (!resumeText.contains("@")) {
            suggestions.add("Include your email address — ATS needs it for contact parsing");
        }
        if (!resumeText.matches("(?s).*\\b(19|20)\\d{2}\\b.*")) {
            suggestions.add("Add dates to experience and education entries (MM/YYYY format)");
        }
        if (!resumeText.contains("skills")) {
            suggestions.add("Add a dedicated 'Skills' section with exact keywords from the job description");
        }
        if (resumeText.contains("\t\t")) {
            suggestions.add("Avoid table/column layouts — they confuse ATS parsers. Use simple single-column format.");
        }

        suggestions.add("Use the exact skill names from the JD (e.g., if JD says 'Spring Boot', write 'Spring Boot' not just 'Spring')");
        suggestions.add("Save resume as .docx or simple PDF — avoid image-based or scanned PDFs");

        return suggestions;
    }

    private String determineShortlistProbability(double matchPercentage) {
        if (matchPercentage >= 70) return "HIGH";
        if (matchPercentage >= 45) return "MEDIUM";
        return "LOW";
    }

    private String generateReadinessMessage(double matchPercentage, double overallScore, int missingCount) {
        if (matchPercentage >= 70) {
            return String.format(
                "🎯 Strong match! Your resume aligns well with this job at %.0f%% skill match. " +
                "Overall score: %.0f/100. You have a HIGH chance of passing ATS and getting shortlisted. Apply now!",
                matchPercentage, overallScore);
        } else if (matchPercentage >= 45) {
            return String.format(
                "📈 Moderate match. You meet %.0f%% of the required skills. " +
                "Overall score: %.0f/100. Add the %d missing skills to your resume to significantly improve your chances.",
                matchPercentage, overallScore, missingCount);
        } else if (matchPercentage > 0) {
            return String.format(
                "⚠️ Low match. Only %.0f%% of required skills found in your resume. " +
                "Overall score: %.0f/100. You need to learn and add %d missing skills before applying.",
                matchPercentage, overallScore, missingCount);
        } else {
            return String.format(
                "❌ No skill match detected. Your resume does not contain the required skills for this job. " +
                "Overall score: %.0f/100. Review the job description carefully and tailor your resume accordingly.",
                overallScore);
        }
    }

    private double round1(double value) {
        return Math.round(value * 10.0) / 10.0;
    }
}
