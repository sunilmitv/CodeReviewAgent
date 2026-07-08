package com.codereview.agent.core.model;

import jakarta.validation.constraints.NotBlank;

public class CodeReviewRequest {

    @NotBlank
    private String owner;

    @NotBlank
    private String repository;

    private Integer pullRequestNumber;

    private String branch;

    public String getOwner() {
        return owner;
    }

    public void setOwner(String owner) {
        this.owner = owner;
    }

    public String getRepository() {
        return repository;
    }

    public void setRepository(String repository) {
        this.repository = repository;
    }

    public Integer getPullRequestNumber() {
        return pullRequestNumber;
    }

    public void setPullRequestNumber(Integer pullRequestNumber) {
        this.pullRequestNumber = pullRequestNumber;
    }

    public String getBranch() {
        return branch;
    }

    public void setBranch(String branch) {
        this.branch = branch;
    }
}
