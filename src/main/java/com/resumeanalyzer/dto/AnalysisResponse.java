package com.resumeanalyzer.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AnalysisResponse {

    private Long id;
    private int score;
    private String label;
    private String summary;
    private List<String> tags;
    private List<String> tagTypes;
    private List<SkillMatch> skills;
    private List<Gap> gaps;
    private List<String> suggestions;
    private boolean success;
    private String errorMessage;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class SkillMatch {
        private String name;
        private int pct;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Gap {
        private String text;
        private String hint;
    }
}
