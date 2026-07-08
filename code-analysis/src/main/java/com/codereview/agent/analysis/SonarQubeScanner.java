package com.codereview.agent.analysis;

import com.codereview.agent.core.exception.CodeReviewException;
import com.codereview.agent.core.model.Issue;
import com.codereview.agent.core.model.Severity;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;

@Service
public class SonarQubeScanner {

    private final AnalysisProperties properties;
    private final HttpClient httpClient = HttpClient.newHttpClient();
    private final ObjectMapper objectMapper = new ObjectMapper();

    public SonarQubeScanner(AnalysisProperties properties) {
        this.properties = properties;
    }

    public List<Issue> scan(String projectKey) {
        if (properties.getSonarQubeUrl() == null || properties.getSonarQubeUrl().isBlank()) {
            return List.of();
        }

        try {
            String url = properties.getSonarQubeUrl() + "/api/issues/search?componentKeys=" + projectKey + "&resolved=false&ps=500";
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .header("Authorization", "Basic " + encodeCredentials())
                    .header("Accept", "application/json")
                    .GET()
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() != 200) {
                throw new CodeReviewException("SonarQube returned HTTP " + response.statusCode());
            }

            return parseIssues(response.body());
        } catch (IOException | InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new CodeReviewException("Failed to call SonarQube API", e);
        }
    }

    private List<Issue> parseIssues(String json) throws IOException {
        List<Issue> issues = new ArrayList<>();
        JsonNode root = objectMapper.readTree(json);
        JsonNode issuesNode = root.path("issues");

        for (JsonNode issueNode : issuesNode) {
            String key = issueNode.path("key").asText();
            String filePath = issueNode.path("component").asText();
            Integer line = issueNode.has("line") ? issueNode.path("line").asInt() : null;
            String severityText = issueNode.path("severity").asText("MINOR");
            String message = issueNode.path("message").asText();
            String type = issueNode.path("type").asText("CODE_SMELL");

            issues.add(new Issue(
                    key,
                    "SonarQube",
                    filePath,
                    line,
                    mapSeverity(severityText),
                    type,
                    message,
                    "Issue detected by SonarQube analysis.",
                    "Review the SonarQube rule and apply the suggested fix."
            ));
        }
        return issues;
    }

    private Severity mapSeverity(String severity) {
        return switch (severity.toUpperCase()) {
            case "BLOCKER", "CRITICAL" -> Severity.CRITICAL;
            case "MAJOR" -> Severity.HIGH;
            case "MINOR" -> Severity.MEDIUM;
            default -> Severity.LOW;
        };
    }

    private String encodeCredentials() {
        String token = properties.getSonarQubeToken() != null ? properties.getSonarQubeToken() : "";
        return Base64.getEncoder().encodeToString((token + ":").getBytes());
    }
}
