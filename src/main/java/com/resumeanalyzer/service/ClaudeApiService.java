package com.resumeanalyzer.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.resumeanalyzer.config.AnthropicConfig;
import com.resumeanalyzer.dto.AnalysisResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.*;

@Service
@RequiredArgsConstructor
@Slf4j
public class ClaudeApiService {

    private final RestTemplate restTemplate;
    private final AnthropicConfig anthropicConfig;
    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * Calls the Anthropic Claude API and parses the structured resume analysis.
     */
    public AnalysisResponse analyzeResume(String resumeText, String jobDescription) {
        String prompt = buildPrompt(resumeText, jobDescription);

        try {
            String rawJson = callClaudeApi(prompt);
            return parseClaudeResponse(rawJson);
        } catch (Exception e) {
            log.error("Error calling Claude API: {}", e.getMessage(), e);
            return AnalysisResponse.builder()
                    .success(false)
                    .errorMessage("Analysis failed: " + e.getMessage())
                    .build();
        }
    }

    private String buildPrompt(String resumeText, String jobDescription) {
        String jobContext = (jobDescription != null && !jobDescription.isBlank())
                ? "The target job description or role is:\n" + jobDescription + "\n\n"
                : "No specific job was provided — do a comprehensive general analysis.\n\n";

        return """
                You are an expert resume analyst and career coach.
                
                """ + jobContext + """
                Analyze the following resume and provide a structured JSON response:
                
                RESUME:
                """ + resumeText + """
                
                Respond ONLY with valid JSON (no markdown fences, no extra text):
                {
                  "score": <integer 40-95>,
                  "label": "<2-4 word verdict like 'Strong but improvable'>",
                  "summary": "<2 sentences: overall quality and key insight>",
                  "tags": ["<tag1>","<tag2>","<tag3>"],
                  "tagTypes": ["green|red|gold","green|red|gold","green|red|gold"],
                  "skills": [
                    {"name":"<skill name>","pct":<0-100>},
                    {"name":"<skill name>","pct":<0-100>},
                    {"name":"<skill name>","pct":<0-100>},
                    {"name":"<skill name>","pct":<0-100>},
                    {"name":"<skill name>","pct":<0-100>}
                  ],
                  "gaps": [
                    {"text":"<gap description>","hint":"<specific actionable fix>"},
                    {"text":"<gap description>","hint":"<specific actionable fix>"},
                    {"text":"<gap description>","hint":"<specific actionable fix>"}
                  ],
                  "suggestions": [
                    "<concrete improvement #1>",
                    "<concrete improvement #2>",
                    "<concrete improvement #3>",
                    "<concrete improvement #4>"
                  ]
                }
                """;
    }

    private String callClaudeApi(String prompt) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("x-api-key", anthropicConfig.getApiKey());
        headers.set("anthropic-version", "2023-06-01");

        Map<String, Object> message = Map.of("role", "user", "content", prompt);
        Map<String, Object> requestBody = new LinkedHashMap<>();
        requestBody.put("model", anthropicConfig.getModel());
        requestBody.put("max_tokens", anthropicConfig.getMaxTokens());
        requestBody.put("messages", List.of(message));

        HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);

        ResponseEntity<String> response = restTemplate.exchange(
                anthropicConfig.getApiUrl(),
                HttpMethod.POST,
                entity,
                String.class
        );

        return response.getBody();
    }

    private AnalysisResponse parseClaudeResponse(String rawApiResponse) throws Exception {
        JsonNode root = objectMapper.readTree(rawApiResponse);
        String content = root.path("content").get(0).path("text").asText();

        // Strip markdown fences if any
        String cleaned = content.replaceAll("```json", "").replaceAll("```", "").trim();
        JsonNode data = objectMapper.readTree(cleaned);

        List<AnalysisResponse.SkillMatch> skills = new ArrayList<>();
        data.path("skills").forEach(s -> skills.add(
                AnalysisResponse.SkillMatch.builder()
                        .name(s.path("name").asText())
                        .pct(s.path("pct").asInt())
                        .build()
        ));

        List<AnalysisResponse.Gap> gaps = new ArrayList<>();
        data.path("gaps").forEach(g -> gaps.add(
                AnalysisResponse.Gap.builder()
                        .text(g.path("text").asText())
                        .hint(g.path("hint").asText())
                        .build()
        ));

        List<String> tags = new ArrayList<>();
        data.path("tags").forEach(t -> tags.add(t.asText()));

        List<String> tagTypes = new ArrayList<>();
        data.path("tagTypes").forEach(t -> tagTypes.add(t.asText()));

        List<String> suggestions = new ArrayList<>();
        data.path("suggestions").forEach(s -> suggestions.add(s.asText()));

        return AnalysisResponse.builder()
                .score(data.path("score").asInt())
                .label(data.path("label").asText())
                .summary(data.path("summary").asText())
                .tags(tags)
                .tagTypes(tagTypes)
                .skills(skills)
                .gaps(gaps)
                .suggestions(suggestions)
                .success(true)
                .build();
    }
}
