package com.codereview.agent.repo;

import com.codereview.agent.core.exception.CodeReviewException;
import com.codereview.agent.core.model.ChangedFile;
import com.codereview.agent.core.model.PullRequest;
import org.kohsuke.github.GHPullRequest;
import org.kohsuke.github.GHPullRequestFileDetail;
import org.kohsuke.github.GitHub;
import org.kohsuke.github.GitHubBuilder;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class GitHubClient {

    private final GitHubProperties properties;

    public GitHubClient(GitHubProperties properties) {
        this.properties = properties;
    }

    public PullRequest fetchPullRequest(String owner, String repository, int prNumber) {
        try {
            GitHub github = buildGitHub();
            GHPullRequest pr = github.getRepository(owner + "/" + repository).getPullRequest(prNumber);

            List<ChangedFile> files = pr.listFiles().toList().stream()
                    .map(this::toChangedFile)
                    .collect(Collectors.toList());

            return new PullRequest(
                    owner,
                    repository,
                    prNumber,
                    pr.getTitle(),
                    pr.getHead().getRef(),
                    pr.getBase().getRef(),
                    files
            );
        } catch (IOException e) {
            throw new CodeReviewException("Failed to fetch pull request " + owner + "/" + repository + "#" + prNumber, e);
        }
    }

    private ChangedFile toChangedFile(GHPullRequestFileDetail detail) {
        ChangedFile.ChangeStatus status = mapStatus(detail.getStatus());
        return new ChangedFile(detail.getFilename(), detail.getPatch(), null, status);
    }

    private ChangedFile.ChangeStatus mapStatus(String status) {
        return switch (status) {
            case "added" -> ChangedFile.ChangeStatus.ADDED;
            case "removed" -> ChangedFile.ChangeStatus.DELETED;
            case "renamed" -> ChangedFile.ChangeStatus.RENAMED;
            default -> ChangedFile.ChangeStatus.MODIFIED;
        };
    }

    private GitHub buildGitHub() throws IOException {
        GitHubBuilder builder = GitHubBuilder.fromEnvironment();
        if (properties.getToken() != null && !properties.getToken().isBlank()) {
            builder.withOAuthToken(properties.getToken());
        }
        if (properties.getApiUrl() != null && !properties.getApiUrl().isBlank()) {
            builder.withEndpoint(properties.getApiUrl());
        }
        return builder.build();
    }
}
