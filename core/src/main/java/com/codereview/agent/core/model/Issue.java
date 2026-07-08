package com.codereview.agent.core.model;

public class Issue {

    private final String id;
    private final String source;
    private final String filePath;
    private final Integer lineNumber;
    private final Severity severity;
    private final String category;
    private final String title;
    private final String description;
    private final String recommendation;

    public Issue(String id, String source, String filePath, Integer lineNumber,
                 Severity severity, String category, String title,
                 String description, String recommendation) {
        this.id = id;
        this.source = source;
        this.filePath = filePath;
        this.lineNumber = lineNumber;
        this.severity = severity;
        this.category = category;
        this.title = title;
        this.description = description;
        this.recommendation = recommendation;
    }

    public String getId() {
        return id;
    }

    public String getSource() {
        return source;
    }

    public String getFilePath() {
        return filePath;
    }

    public Integer getLineNumber() {
        return lineNumber;
    }

    public Severity getSeverity() {
        return severity;
    }

    public String getCategory() {
        return category;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public String getRecommendation() {
        return recommendation;
    }
}
