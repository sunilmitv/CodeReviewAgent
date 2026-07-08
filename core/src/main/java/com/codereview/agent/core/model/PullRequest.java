package com.codereview.agent.core.model;

import java.util.List;

public class PullRequest {

    private final String owner;
    private final String repository;
    private final int number;
    private final String title;
    private final String headBranch;
    private final String baseBranch;
    private final List<ChangedFile> changedFiles;

    public PullRequest(String owner, String repository, int number, String title,
                       String headBranch, String baseBranch, List<ChangedFile> changedFiles) {
        this.owner = owner;
        this.repository = repository;
        this.number = number;
        this.title = title;
        this.headBranch = headBranch;
        this.baseBranch = baseBranch;
        this.changedFiles = changedFiles;
    }

    public String getOwner() {
        return owner;
    }

    public String getRepository() {
        return repository;
    }

    public int getNumber() {
        return number;
    }

    public String getTitle() {
        return title;
    }

    public String getHeadBranch() {
        return headBranch;
    }

    public String getBaseBranch() {
        return baseBranch;
    }

    public List<ChangedFile> getChangedFiles() {
        return changedFiles;
    }
}
