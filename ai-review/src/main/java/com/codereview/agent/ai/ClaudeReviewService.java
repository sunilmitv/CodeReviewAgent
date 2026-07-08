package com.codereview.agent.ai;

import com.codereview.agent.core.model.ChangedFile;
import com.codereview.agent.core.model.Issue;
import com.codereview.agent.core.model.Severity;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import dev.langchain4j.model.chat.ChatLanguageModel;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@Service
public class ClaudeReviewService {

    private final Optional<ChatLanguageModel> chatModel;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public ClaudeReviewService(@Autowired(required = false) ChatLanguageModel chatModel) {
        this.chatModel = Optional.ofNullable(chatModel);
    }

    public List<Issue> reviewFiles(List<ChangedFile> files) {
        if (files == null || files.isEmpty()) {
            return List.of();
        }

        if (chatModel.isEmpty()) {
            return List.of(new Issue(
                    UUID.randomUUID().toString(),
                    "Claude",
                    "",
                    0,
                    Severity.LOW,
                    "AI",
                    "AI review skipped",
                    "No Anthropic API key configured. AI review is disabled.",
                    "Set ai.api-key or ANTHROPIC_API_KEY to enable Claude review."
            ));
        }

        String prompt = buildPrompt(files);
        String response = chatModel.get().generate(prompt);
        return parseResponse(response);
    }

    private String buildPrompt(List<ChangedFile> files) {
        StringBuilder builder = new StringBuilder();
        builder.append("You are a senior Java engineer and security reviewer. ");
        builder.append("Review the following changed Java files for code quality, performance, security, ");
        builder.append("and Spring Boot best practices. Return ONLY a JSON array with no markdown.\n\n");
        builder.append("Each object must contain: filePath, lineNumber (integer), severity (LOW|MEDIUM|HIGH|CRITICAL), ");
        builder.append("category (Security|Performance|Maintainability|Spring Boot), title (short), ");
        builder.append("description, and recommendation.\n\n");

        for (ChangedFile file : files) {
            if (!file.getFilePath().endsWith(".java")) {
                continue;
            }
            builder.append("--- FILE: ").append(file.getFilePath()).append(" ---\n");
            String content = file.getRawContent() != null ? file.getRawContent() : file.getPatch();
            if (content != null) {
                builder.append(content).append("\n\n");
            }
        }

        builder.append("\nJSON output:");
        return builder.toString();
    }

    private List<Issue> parseResponse(String response) {
        try {
            String json = extractJson(response);
            List<Map<String, Object>> rawIssues = objectMapper.readValue(json, new TypeReference<>() {});
            return rawIssues.stream()
                    .map(this::toIssue)
                    .toList();
        } catch (JsonProcessingException e) {
            return List.of(new Issue(
                    UUID.randomUUID().toString(),
                    "Claude",
                    "",
                    0,
                    Severity.LOW,
                    "AI",
                    "AI review response could not be parsed",
                    e.getMessage(),
                    "Check the AI response format and prompt."
            ));
        }
    }

    private String extractJson(String response) {
        String trimmed = response.trim();
        if (trimmed.startsWith("```")) {
            int start = trimmed.indexOf("[") != -1 ? trimmed.indexOf("[") : trimmed.indexOf("{");
            int end = trimmed.lastIndexOf("]") != -1 ? trimmed.lastIndexOf("]") + 1 : trimmed.lastIndexOf("}") + 1;
            return trimmed.substring(start, end);
        }
        return trimmed;
    }

    private Issue toIssue(Map<String, Object> map) {
        String filePath = map.getOrDefault("filePath", "").toString();
        Integer lineNumber = parseLineNumber(map.get("lineNumber"));
        Severity severity = parseSeverity(map.get("severity"));
        String category = map.getOrDefault("category", "General").toString();
        String title = map.getOrDefault("title", "Untitled").toString();
        String description = map.getOrDefault("description", "").toString();
        String recommendation = map.getOrDefault("recommendation", "").toString();

        return new Issue(
                UUID.randomUUID().toString(),
                "Claude",
                filePath,
                lineNumber,
                severity,
                category,
                title,
                description,
                recommendation
        );
    }

    private Integer parseLineNumber(Object value) {
        if (value == null) {
            return 0;
        }
        try {
            return Integer.parseInt(value.toString());
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private Severity parseSeverity(Object value) {
        if (value == null) {
            return Severity.LOW;
        }
        try {
            return Severity.valueOf(value.toString().toUpperCase());
        } catch (IllegalArgumentException e) {
            return Severity.LOW;
        }
    }
}
