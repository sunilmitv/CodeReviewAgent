package com.codereview.agent.web.service;

import com.codereview.agent.core.config.CommonProperties;
import com.codereview.agent.core.exception.CodeReviewException;
import com.codereview.agent.core.model.ChangedFile;
import com.codereview.agent.core.model.CodeReview;
import com.codereview.agent.core.model.CodeReviewRequest;
import com.codereview.agent.core.model.Issue;
import com.codereview.agent.core.model.PullRequest;
import com.codereview.agent.analysis.CodeAnalysisService;
import com.codereview.agent.ai.ClaudeReviewService;
import com.codereview.agent.report.ReportGenerator;
import com.codereview.agent.repo.GitHubClient;
import com.codereview.agent.repo.JGitService;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

@Service
public class ReviewOrchestratorService {

    private final GitHubClient gitHubClient;
    private final JGitService jGitService;
    private final CodeAnalysisService codeAnalysisService;
    private final ClaudeReviewService claudeReviewService;
    private final ReportGenerator reportGenerator;
    private final CommonProperties commonProperties;

    public ReviewOrchestratorService(GitHubClient gitHubClient,
                                     JGitService jGitService,
                                     CodeAnalysisService codeAnalysisService,
                                     ClaudeReviewService claudeReviewService,
                                     ReportGenerator reportGenerator,
                                     CommonProperties commonProperties) {
        this.gitHubClient = gitHubClient;
        this.jGitService = jGitService;
        this.codeAnalysisService = codeAnalysisService;
        this.claudeReviewService = claudeReviewService;
        this.reportGenerator = reportGenerator;
        this.commonProperties = commonProperties;
    }

    public CodeReview review(CodeReviewRequest request) {
        String repositoryUrl = "https://github.com/" + request.getOwner() + "/" + request.getRepository();
        String prNumber = request.getPullRequestNumber() != null ? request.getPullRequestNumber().toString() : null;

        PullRequest pullRequest = null;
        if (request.getPullRequestNumber() != null) {
            pullRequest = gitHubClient.fetchPullRequest(request.getOwner(), request.getRepository(), request.getPullRequestNumber());
        }

        String branch = resolveBranch(request, pullRequest);
        Path projectPath = cloneRepository(request, branch);
        List<ChangedFile> changedFiles = resolveChangedFiles(request, pullRequest, projectPath);

        List<Issue> issues = new ArrayList<>();
        issues.addAll(codeAnalysisService.analyze(changedFiles, projectPath, request.getRepository()));
        issues.addAll(claudeReviewService.reviewFiles(changedFiles));

        String summary = "Reviewed " + changedFiles.size() + " files with " + issues.size() + " issues.";
        return reportGenerator.generate(repositoryUrl, prNumber, branch, issues, summary);
    }

    private String resolveBranch(CodeReviewRequest request, PullRequest pullRequest) {
        if (request.getBranch() != null && !request.getBranch().isBlank()) {
            return request.getBranch();
        }
        if (pullRequest != null) {
            return pullRequest.getHeadBranch();
        }
        throw new CodeReviewException("Either branch or pullRequestNumber must be provided");
    }

    private Path cloneRepository(CodeReviewRequest request, String branch) {
        Path workspace = commonProperties.getWorkspacePath() != null
                ? Path.of(commonProperties.getWorkspacePath())
                : Path.of(System.getProperty("java.io.tmpdir"), "code-review-agent");
        return jGitService.cloneRepository(request.getOwner(), request.getRepository(), branch, workspace);
    }

    private List<ChangedFile> resolveChangedFiles(CodeReviewRequest request, PullRequest pullRequest, Path projectPath) {
        if (pullRequest != null) {
            return pullRequest.getChangedFiles().stream()
                    .map(file -> loadRawContent(file, projectPath))
                    .toList();
        }

        try {
            return Files.walk(projectPath)
                    .filter(path -> path.toString().endsWith(".java"))
                    .map(path -> toChangedFile(path, projectPath))
                    .toList();
        } catch (IOException e) {
            throw new CodeReviewException("Failed to list repository files", e);
        }
    }

    private ChangedFile loadRawContent(ChangedFile file, Path projectPath) {
        Path filePath = projectPath.resolve(file.getFilePath());
        if (filePath.toFile().exists()) {
            try {
                String rawContent = Files.readString(filePath);
                return new ChangedFile(file.getFilePath(), file.getPatch(), rawContent, file.getStatus());
            } catch (IOException e) {
                return file;
            }
        }
        return file;
    }

    private ChangedFile toChangedFile(Path path, Path projectPath) {
        String relative = projectPath.relativize(path).toString().replace("\\", "/");
        try {
            String content = Files.readString(path);
            return new ChangedFile(relative, null, content, ChangedFile.ChangeStatus.MODIFIED);
        } catch (IOException e) {
            return new ChangedFile(relative, null, null, ChangedFile.ChangeStatus.MODIFIED);
        }
    }
}
