package com.resumeanalyzer.service;

import com.resumeanalyzer.dto.AnalysisResponse;
import com.resumeanalyzer.model.AnalysisResult;
import com.resumeanalyzer.repository.AnalysisResultRepository;
import com.resumeanalyzer.util.ResumeParserUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class ResumeAnalysisService {

    private final ResumeParserUtil resumeParserUtil;
    private final ClaudeApiService claudeApiService;
    private final AnalysisResultRepository repository;

    /**
     * Full pipeline: parse → analyze → persist → return.
     */
    public AnalysisResponse analyze(MultipartFile file, String jobDescription) throws IOException {
        log.info("Starting analysis for file: {}", file.getOriginalFilename());

        // 1. Extract text from uploaded file
        String resumeText = resumeParserUtil.extractText(file);
        log.debug("Extracted {} characters from resume", resumeText.length());

        // 2. Send to Claude API for analysis
        AnalysisResponse response = claudeApiService.analyzeResume(resumeText, jobDescription);

        if (!response.isSuccess()) {
            log.warn("Analysis failed: {}", response.getErrorMessage());
            return response;
        }

        // 3. Persist the result
        AnalysisResult entity = AnalysisResult.builder()
                .fileName(file.getOriginalFilename())
                .jobDescription(jobDescription)
                .resumeText(resumeText.length() > 5000
                        ? resumeText.substring(0, 5000) : resumeText)
                .score(response.getScore())
                .scoreLabel(response.getLabel())
                .summary(response.getSummary())
                .build();

        AnalysisResult saved = repository.save(entity);
        response.setId(saved.getId());

        log.info("Analysis complete. Score: {}, ID: {}", response.getScore(), saved.getId());
        return response;
    }

    /**
     * Retrieve all past analysis results ordered by most recent.
     */
    public List<AnalysisResult> getHistory() {
        return repository.findAllByOrderByAnalyzedAtDesc();
    }

    /**
     * Retrieve a single analysis result by ID.
     */
    public AnalysisResult getById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Analysis result not found: " + id));
    }
}
