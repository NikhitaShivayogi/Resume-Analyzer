package com.resumeanalyzer.repository;

import com.resumeanalyzer.model.AnalysisResult;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AnalysisResultRepository extends JpaRepository<AnalysisResult, Long> {

    @Query("SELECT a FROM AnalysisResult a WHERE a.resume.user.id = :userId ORDER BY a.createdAt DESC")
    List<AnalysisResult> findByUserIdOrderByCreatedAtDesc(@Param("userId") Long userId);

    @Query("SELECT a FROM AnalysisResult a WHERE a.resume.id = :resumeId ORDER BY a.createdAt DESC")
    List<AnalysisResult> findByResumeIdOrderByCreatedAtDesc(@Param("resumeId") Long resumeId);

    @Query("SELECT COUNT(a) FROM AnalysisResult a WHERE a.resume.user.id = :userId")
    long countByUserId(@Param("userId") Long userId);

    @Query("SELECT AVG(a.overallScore) FROM AnalysisResult a WHERE a.resume.user.id = :userId")
    Double getAverageScoreByUserId(@Param("userId") Long userId);
}
