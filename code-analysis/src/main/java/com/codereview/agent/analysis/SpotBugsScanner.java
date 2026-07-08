package com.codereview.agent.analysis;

import com.codereview.agent.core.model.Issue;
import com.codereview.agent.core.model.Severity;
import org.springframework.stereotype.Service;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

@Service
public class SpotBugsScanner {

    private final AnalysisProperties properties;

    public SpotBugsScanner(AnalysisProperties properties) {
        this.properties = properties;
    }

    public List<Issue> scan(Path projectPath) {
        Path reportPath = projectPath.resolve(properties.getSpotBugsReportPath());
        if (!reportPath.toFile().exists()) {
            return List.of();
        }

        List<Issue> issues = new ArrayList<>();
        try {
            DocumentBuilder builder = DocumentBuilderFactory.newInstance().newDocumentBuilder();
            Document document = builder.parse(reportPath.toFile());
            NodeList bugNodes = document.getElementsByTagName("BugInstance");

            for (int i = 0; i < bugNodes.getLength(); i++) {
                Element bugElement = (Element) bugNodes.item(i);
                String type = bugElement.getAttribute("type");
                String category = bugElement.getAttribute("category");
                String rank = bugElement.getAttribute("rank");

                String filePath = "";
                int line = 0;
                NodeList sourceNodes = bugElement.getElementsByTagName("SourceLine");
                if (sourceNodes.getLength() > 0) {
                    Element sourceElement = (Element) sourceNodes.item(0);
                    filePath = sourceElement.getAttribute("sourcepath");
                    line = parseInt(sourceElement.getAttribute("start"));
                }

                String shortMessage = bugElement.getAttribute("type");
                issues.add(new Issue(
                        type + "-" + i,
                        "SpotBugs",
                        filePath,
                        line,
                        mapSeverity(rank),
                        category,
                        shortMessage,
                        "SpotBugs detected a potential bug.",
                        "Review the SpotBugs report and fix the flagged pattern."
                ));
            }
        } catch (Exception e) {
            throw new RuntimeException("Failed to parse SpotBugs report", e);
        }
        return issues;
    }

    private Severity mapSeverity(String rank) {
        try {
            int r = Integer.parseInt(rank);
            return r <= 5 ? Severity.CRITICAL : r <= 10 ? Severity.HIGH : r <= 15 ? Severity.MEDIUM : Severity.LOW;
        } catch (NumberFormatException e) {
            return Severity.MEDIUM;
        }
    }

    private int parseInt(String value) {
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}
