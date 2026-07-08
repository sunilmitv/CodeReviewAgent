# AI Code Review Agent

A Spring Boot 3.x multi-module AI agent that reads a Java codebase, reviews it, and returns a structured report with code quality, security, performance, and Spring Boot best-practice findings.

## Tech Stack

- **Java 17**
- **Spring Boot 3.3.2**
- **Maven 3.9+**
- **LangChain4j** with **Anthropic Claude Sonnet**
- **GitHub API** (`kohsuke/github-api`)
- **JGit** (Eclipse)
- **JavaParser** for AST-based analysis
- **SonarQube API**, **SpotBugs** XML report parsing, **OWASP Dependency Check** XML report parsing

## Modules

| Module | Responsibility |
|--------|----------------|
| `core` | Shared domain models, exceptions, and configuration |
| `repository-access` | GitHub client and JGit cloning |
| `code-analysis` | JavaParser, SonarQube, SpotBugs, OWASP scanners |
| `ai-review` | LangChain4j + Claude review service |
| `report-generation` | Structured report generation with severity levels |
| `web-api` | Spring Boot REST API and orchestration |

## Build

```bash
mvn clean install -DskipTests
```

## Run

```bash
cd web-api
mvn spring-boot:run
```

Or run the executable JAR:

```bash
java -jar web-api/target/web-api-1.0.0-SNAPSHOT.jar
```

## Configuration

Set the following environment variables or edit `web-api/src/main/resources/application.yml`:

| Variable | Description |
|----------|-------------|
| `GITHUB_TOKEN` | Personal access token for GitHub API and JGit cloning |
| `ANTHROPIC_API_KEY` | Anthropic API key for Claude Sonnet |
| `SONARQUBE_URL` | Optional SonarQube server URL |
| `SONARQUBE_TOKEN` | Optional SonarQube token |
| `app.workspace-path` | Directory where repositories are cloned |

## API

### Trigger a review by pull request

```bash
curl -X POST http://localhost:8080/api/reviews \
  -H "Content-Type: application/json" \
  -d '{
    "owner": "octocat",
    "repository": "Hello-World",
    "pullRequestNumber": 1
  }'
```

### Trigger a review by branch

```bash
curl -X POST http://localhost:8080/api/reviews \
  -H "Content-Type: application/json" \
  -d '{
    "owner": "octocat",
    "repository": "Hello-World",
    "branch": "main"
  }'
```

## Security Scanners

- **SonarQube**: The agent queries the SonarQube `/api/issues/search` endpoint for unresolved issues.
- **SpotBugs**: Run SpotBugs separately (`mvn spotbugs:spotbugs`) and point the agent to `target/spotbugsXml.xml`.
- **OWASP Dependency Check**: Run separately (`mvn dependency-check:check`) and point the agent to `target/dependency-check-report.xml`.

## Notes

- The agent clones the target repository to the configured workspace path.
- GitHub PR files are enriched with raw content from the cloned repository before analysis.
- AI review is skipped if no `.java` files are present.
