package com.codereview.agent.analysis;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties
@ConfigurationProperties(prefix = "analysis")
public class AnalysisProperties {

    private String sonarQubeUrl;
    private String sonarQubeToken;
    private String spotBugsReportPath = "target/spotbugsXml.xml";
    private String owaspReportPath = "target/dependency-check-report.xml";

    public String getSonarQubeUrl() {
        return sonarQubeUrl;
    }

    public void setSonarQubeUrl(String sonarQubeUrl) {
        this.sonarQubeUrl = sonarQubeUrl;
    }

    public String getSonarQubeToken() {
        return sonarQubeToken;
    }

    public void setSonarQubeToken(String sonarQubeToken) {
        this.sonarQubeToken = sonarQubeToken;
    }

    public String getSpotBugsReportPath() {
        return spotBugsReportPath;
    }

    public void setSpotBugsReportPath(String spotBugsReportPath) {
        this.spotBugsReportPath = spotBugsReportPath;
    }

    public String getOwaspReportPath() {
        return owaspReportPath;
    }

    public void setOwaspReportPath(String owaspReportPath) {
        this.owaspReportPath = owaspReportPath;
    }
}
