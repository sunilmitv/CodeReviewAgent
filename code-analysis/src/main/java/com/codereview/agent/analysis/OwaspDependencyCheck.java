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
public class OwaspDependencyCheck {

    private final AnalysisProperties properties;

    public OwaspDependencyCheck(AnalysisProperties properties) {
        this.properties = properties;
    }

    public List<Issue> scan(Path projectPath) {
        Path reportPath = projectPath.resolve(properties.getOwaspReportPath());
        if (!reportPath.toFile().exists()) {
            return List.of();
        }

        List<Issue> issues = new ArrayList<>();
        try {
            DocumentBuilder builder = DocumentBuilderFactory.newInstance().newDocumentBuilder();
            Document document = builder.parse(reportPath.toFile());
            NodeList dependencyNodes = document.getElementsByTagName("dependency");

            for (int i = 0; i < dependencyNodes.getLength(); i++) {
                Element dependencyElement = (Element) dependencyNodes.item(i);
                String filePath = dependencyElement.getElementsByTagName("fileName").item(0).getTextContent();

                NodeList vulnerabilityNodes = dependencyElement.getElementsByTagName("vulnerability");
                for (int j = 0; j < vulnerabilityNodes.getLength(); j++) {
                    Element vulnerabilityElement = (Element) vulnerabilityNodes.item(j);
                    String cve = vulnerabilityElement.getElementsByTagName("name").item(0).getTextContent();
                    String severityText = vulnerabilityElement.getElementsByTagName("severity").item(0).getTextContent();
                    String description = vulnerabilityElement.getElementsByTagName("description").getLength() > 0
                            ? vulnerabilityElement.getElementsByTagName("description").item(0).getTextContent()
                            : "";

                    issues.add(new Issue(
                            cve,
                            "OWASP Dependency Check",
                            filePath,
                            0,
                            mapSeverity(severityText),
                            "Vulnerability",
                            cve,
                            description,
                            "Upgrade the dependency to a version without the CVE."
                    ));
                }
            }
        } catch (Exception e) {
            throw new RuntimeException("Failed to parse OWASP Dependency Check report", e);
        }
        return issues;
    }

    private Severity mapSeverity(String severity) {
        return switch (severity.toUpperCase()) {
            case "CRITICAL" -> Severity.CRITICAL;
            case "HIGH" -> Severity.HIGH;
            case "MEDIUM", "MODERATE" -> Severity.MEDIUM;
            default -> Severity.LOW;
        };
    }
}
