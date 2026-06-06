package com.resumeanalyzer;

import com.resumeanalyzer.dto.AnalysisResponse;
import com.resumeanalyzer.model.AnalysisResult;
import com.resumeanalyzer.repository.AnalysisResultRepository;
import com.resumeanalyzer.service.ClaudeApiService;
import com.resumeanalyzer.service.ResumeAnalysisService;
import com.resumeanalyzer.util.ResumeParserUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.mock.web.MockMultipartFile;

import java.io.IOException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class ResumeAnalysisServiceTest {

    private ResumeParserUtil parserUtil;
    private ClaudeApiService claudeApiService;
    private AnalysisResultRepository repository;
    private ResumeAnalysisService service;

    @BeforeEach
    void setUp() {
        parserUtil = mock(ResumeParserUtil.class);
        claudeApiService = mock(ClaudeApiService.class);
        repository = mock(AnalysisResultRepository.class);
        service = new ResumeAnalysisService(parserUtil, claudeApiService, repository);
    }

    @Test
    void analyze_shouldReturnSuccessfulResponse() throws IOException {
        MockMultipartFile file = new MockMultipartFile(
                "file", "resume.pdf", "application/pdf", "dummy content".getBytes()
        );

        AnalysisResponse mockResponse = AnalysisResponse.builder()
                .score(82)
                .label("Strong candidate")
                .summary("Excellent technical background with clear achievements.")
                .tags(List.of("ATS-friendly"))
                .tagTypes(List.of("green"))
                .skills(List.of(AnalysisResponse.SkillMatch.builder().name("Java").pct(90).build()))
                .gaps(List.of(AnalysisResponse.Gap.builder().text("Missing metrics").hint("Add numbers").build()))
                .suggestions(List.of("Improve summary"))
                .success(true)
                .build();

        AnalysisResult savedEntity = AnalysisResult.builder().id(1L).score(82).build();

        when(parserUtil.extractText(any())).thenReturn("Sample resume text");
        when(claudeApiService.analyzeResume(anyString(), anyString())).thenReturn(mockResponse);
        when(repository.save(any())).thenReturn(savedEntity);

        AnalysisResponse result = service.analyze(file, "Java Developer");

        assertTrue(result.isSuccess());
        assertEquals(82, result.getScore());
        assertEquals(1L, result.getId());
        verify(repository, times(1)).save(any());
    }

    @Test
    void analyze_shouldHandleApiFailure() throws IOException {
        MockMultipartFile file = new MockMultipartFile(
                "file", "resume.txt", "text/plain", "resume text".getBytes()
        );

        when(parserUtil.extractText(any())).thenReturn("text");
        when(claudeApiService.analyzeResume(anyString(), anyString())).thenReturn(
                AnalysisResponse.builder().success(false).errorMessage("API error").build()
        );

        AnalysisResponse result = service.analyze(file, "");

        assertFalse(result.isSuccess());
        assertEquals("API error", result.getErrorMessage());
        verify(repository, never()).save(any());
    }
}
