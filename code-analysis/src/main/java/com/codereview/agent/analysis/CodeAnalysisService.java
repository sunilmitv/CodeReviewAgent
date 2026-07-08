package com.codereview.agent.analysis;

import com.codereview.agent.core.model.ChangedFile;
import com.codereview.agent.core.model.Issue;
import org.springframework.stereotype.Service;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

@Service
public class CodeAnalysisService {

    private final JavaCodeAnalyzer javaCodeAnalyzer;
    private final SonarQubeScanner sonarQubeScanner;
    private final SpotBugsScanner spotBugsScanner;
    private final OwaspDependencyCheck owaspDependencyCheck;

    public CodeAnalysisService(JavaCodeAnalyzer javaCodeAnalyzer,
                               SonarQubeScanner sonarQubeScanner,
                               SpotBugsScanner spotBugsScanner,
                               OwaspDependencyCheck owaspDependencyCheck) {
        this.javaCodeAnalyzer = javaCodeAnalyzer;
        this.sonarQubeScanner = sonarQubeScanner;
        this.spotBugsScanner = spotBugsScanner;
        this.owaspDependencyCheck = owaspDependencyCheck;
    }

    public List<Issue> analyze(List<ChangedFile> changedFiles, Path projectPath, String sonarProjectKey) {
        List<Issue> issues = new ArrayList<>();
        issues.addAll(javaCodeAnalyzer.analyzeFiles(changedFiles));
        issues.addAll(sonarQubeScanner.scan(sonarProjectKey));
        issues.addAll(spotBugsScanner.scan(projectPath));
        issues.addAll(owaspDependencyCheck.scan(projectPath));
        return issues;
    }
}
