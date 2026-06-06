package com.resumeanalyzer.controller;

import com.resumeanalyzer.dto.AnalysisResponse;
import com.resumeanalyzer.model.AnalysisResult;
import com.resumeanalyzer.service.ResumeAnalysisService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*")
public class ResumeController {

    private final ResumeAnalysisService analysisService;

    /**
     * POST /api/analyze
     * Accepts a resume file and optional job description.
     * Returns a structured AI analysis.
     */
    @PostMapping("/analyze")
    public ResponseEntity<AnalysisResponse> analyzeResume(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "jobDescription", required = false, defaultValue = "") String jobDescription
    ) {
        if (file.isEmpty()) {
            return ResponseEntity.badRequest().body(
                    AnalysisResponse.builder()
                            .success(false)
                            .errorMessage("Please upload a resume file.")
                            .build()
            );
        }

        try {
            AnalysisResponse response = analysisService.analyze(file, jobDescription);
            return ResponseEntity.ok(response);
        } catch (IllegalArgumentException e) {
            log.warn("Invalid file type: {}", e.getMessage());
            return ResponseEntity.badRequest().body(
                    AnalysisResponse.builder()
                            .success(false)
                            .errorMessage(e.getMessage())
                            .build()
            );
        } catch (IOException e) {
            log.error("File parsing error: {}", e.getMessage(), e);
            return ResponseEntity.internalServerError().body(
                    AnalysisResponse.builder()
                            .success(false)
                            .errorMessage("Could not read the file. Please try again.")
                            .build()
            );
        }
    }

    /**
     * GET /api/history
     * Returns all past analysis records ordered by most recent.
     */
    @GetMapping("/history")
    public ResponseEntity<List<AnalysisResult>> getHistory() {
        return ResponseEntity.ok(analysisService.getHistory());
    }

    /**
     * GET /api/history/{id}
     * Returns a single analysis record by ID.
     */
    @GetMapping("/history/{id}")
    public ResponseEntity<AnalysisResult> getById(@PathVariable Long id) {
        try {
            return ResponseEntity.ok(analysisService.getById(id));
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
}
