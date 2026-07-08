package com.codereview.agent.report;

import com.codereview.agent.core.model.CodeReview;
import com.codereview.agent.core.model.Issue;
import com.codereview.agent.core.model.Severity;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class ReportGenerator {

    private final ObjectMapper objectMapper;

    public ReportGenerator() {
        this.objectMapper = new ObjectMapper();
        this.objectMapper.enable(SerializationFeature.INDENT_OUTPUT);
    }

    public CodeReview generate(String repositoryUrl, String pullRequestNumber, String branch,
                               List<Issue> issues, String summary) {
        Map<String, Object> metadata = Map.of(
                "totalIssues", issues.size(),
                "criticalCount", countBySeverity(issues, Severity.CRITICAL),
                "highCount", countBySeverity(issues, Severity.HIGH),
                "mediumCount", countBySeverity(issues, Severity.MEDIUM),
                "lowCount", countBySeverity(issues, Severity.LOW)
        );

        return new CodeReview(
                UUID.randomUUID().toString(),
                repositoryUrl,
                pullRequestNumber,
                branch,
                Instant.now(),
                issues,
                summary,
                metadata
        );
    }

    public String toJson(CodeReview review) {
        try {
            return objectMapper.writeValueAsString(review);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to serialize report", e);
        }
    }

    private long countBySeverity(List<Issue> issues, Severity severity) {
        return issues.stream()
                .filter(i -> i.getSeverity() == severity)
                .count();
    }
}
