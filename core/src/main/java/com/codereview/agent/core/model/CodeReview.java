package com.codereview.agent.core.model;

import java.time.Instant;
import java.util.List;
import java.util.Map;

public class CodeReview {

    private final String reviewId;
    private final String repositoryUrl;
    private final String pullRequestNumber;
    private final String branch;
    private final Instant reviewedAt;
    private final List<Issue> issues;
    private final String summary;
    private final Map<String, Object> metadata;

    public CodeReview(String reviewId, String repositoryUrl, String pullRequestNumber,
                      String branch, Instant reviewedAt, List<Issue> issues,
                      String summary, Map<String, Object> metadata) {
        this.reviewId = reviewId;
        this.repositoryUrl = repositoryUrl;
        this.pullRequestNumber = pullRequestNumber;
        this.branch = branch;
        this.reviewedAt = reviewedAt;
        this.issues = issues;
        this.summary = summary;
        this.metadata = metadata;
    }

    public String getReviewId() {
        return reviewId;
    }

    public String getRepositoryUrl() {
        return repositoryUrl;
    }

    public String getPullRequestNumber() {
        return pullRequestNumber;
    }

    public String getBranch() {
        return branch;
    }

    public Instant getReviewedAt() {
        return reviewedAt;
    }

    public List<Issue> getIssues() {
        return issues;
    }

    public String getSummary() {
        return summary;
    }

    public Map<String, Object> getMetadata() {
        return metadata;
    }
}
