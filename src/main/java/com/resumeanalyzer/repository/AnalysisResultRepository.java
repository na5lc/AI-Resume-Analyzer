package com.resumeanalyzer.repository;

import com.resumeanalyzer.model.AnalysisResult;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AnalysisResultRepository extends JpaRepository<AnalysisResult, Long> {

    List<AnalysisResult> findAllByOrderByAnalyzedAtDesc();

    List<AnalysisResult> findByFileNameContainingIgnoreCase(String fileName);
}
