package com.codereview.agent.core.model;

public class ChangedFile {

    private final String filePath;
    private final String patch;
    private final String rawContent;
    private final ChangeStatus status;

    public ChangedFile(String filePath, String patch, String rawContent, ChangeStatus status) {
        this.filePath = filePath;
        this.patch = patch;
        this.rawContent = rawContent;
        this.status = status;
    }

    public String getFilePath() {
        return filePath;
    }

    public String getPatch() {
        return patch;
    }

    public String getRawContent() {
        return rawContent;
    }

    public ChangeStatus getStatus() {
        return status;
    }

    public enum ChangeStatus {
        ADDED,
        MODIFIED,
        DELETED,
        RENAMED
    }
}
