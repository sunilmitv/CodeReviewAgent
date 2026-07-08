package com.codereview.agent.analysis;

import com.codereview.agent.core.model.ChangedFile;
import com.codereview.agent.core.model.Issue;
import com.codereview.agent.core.model.Severity;
import com.github.javaparser.JavaParser;
import com.github.javaparser.ParseResult;
import com.github.javaparser.ast.CompilationUnit;
import com.github.javaparser.ast.body.MethodDeclaration;
import com.github.javaparser.ast.comments.LineComment;
import com.github.javaparser.ast.expr.MethodCallExpr;
import com.github.javaparser.ast.stmt.CatchClause;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class JavaCodeAnalyzer {

    private final JavaParser javaParser = new JavaParser();

    public List<Issue> analyzeFiles(List<ChangedFile> files) {
        List<Issue> issues = new ArrayList<>();
        for (ChangedFile file : files) {
            if (!isJavaFile(file.getFilePath())) {
                continue;
            }
            String content = file.getRawContent() != null ? file.getRawContent() : file.getPatch();
            if (content == null || content.isBlank()) {
                continue;
            }
            issues.addAll(analyzeContent(file.getFilePath(), content));
        }
        return issues;
    }

    private List<Issue> analyzeContent(String filePath, String content) {
        List<Issue> issues = new ArrayList<>();
        ParseResult<CompilationUnit> result = javaParser.parse(content);
        if (!result.isSuccessful() || result.getResult().isEmpty()) {
            return issues;
        }

        CompilationUnit cu = result.getResult().get();

        detectEmptyCatchBlocks(cu, filePath, issues);
        detectSystemOutPrint(cu, filePath, issues);
        detectTodoComments(cu, filePath, issues);
        detectLargeMethods(cu, filePath, issues);

        return issues;
    }

    private void detectEmptyCatchBlocks(CompilationUnit cu, String filePath, List<Issue> issues) {
        cu.findAll(CatchClause.class).forEach(catchClause -> {
            if (catchClause.getBody().getStatements().isEmpty()) {
                issues.add(new Issue(
                        UUID.randomUUID().toString(),
                        "JavaParser",
                        filePath,
                        catchClause.getBegin().map(p -> p.line).orElse(0),
                        Severity.HIGH,
                        "Security",
                        "Empty catch block",
                        "Empty catch blocks swallow exceptions and hide runtime failures.",
                        "Log the exception or rethrow a domain-specific exception."
                ));
            }
        });
    }

    private void detectSystemOutPrint(CompilationUnit cu, String filePath, List<Issue> issues) {
        cu.findAll(MethodCallExpr.class).forEach(call -> {
            String name = call.getNameAsString();
            if (name.equals("print") || name.equals("println") || name.equals("printf")) {
                call.getScope().ifPresent(scope -> {
                    String scopeName = scope.toString();
                    if (scopeName.equals("System.out") || scopeName.equals("System.err")) {
                        issues.add(new Issue(
                                UUID.randomUUID().toString(),
                                "JavaParser",
                                filePath,
                                call.getBegin().map(p -> p.line).orElse(0),
                                Severity.MEDIUM,
                                "Logging",
                                "Use of System.out/System.err",
                                "Console logging should be replaced with a structured logger.",
                                "Use SLF4J/Logback instead of System.out."
                        ));
                    }
                });
            }
        });
    }

    private void detectTodoComments(CompilationUnit cu, String filePath, List<Issue> issues) {
        cu.getAllComments().forEach(comment -> {
            String text = comment.getContent().toLowerCase();
            if (text.contains("todo") || text.contains("fixme")) {
                int line = comment.getBegin().map(p -> p.line).orElse(0);
                issues.add(new Issue(
                        UUID.randomUUID().toString(),
                        "JavaParser",
                        filePath,
                        line,
                        Severity.LOW,
                        "Maintenance",
                        "Unresolved TODO/FIXME comment",
                        "Unresolved TODO/FIXME comments indicate incomplete work.",
                        "Resolve the item or create a tracked issue."
                ));
            }
        });
    }

    private void detectLargeMethods(CompilationUnit cu, String filePath, List<Issue> issues) {
        cu.findAll(MethodDeclaration.class).forEach(method -> {
            int lineCount = method.getEnd().map(p -> p.line).orElse(0) - method.getBegin().map(p -> p.line).orElse(0);
            if (lineCount > 60) {
                issues.add(new Issue(
                        UUID.randomUUID().toString(),
                        "JavaParser",
                        filePath,
                        method.getBegin().map(p -> p.line).orElse(0),
                        Severity.MEDIUM,
                        "Maintainability",
                        "Method is too large",
                        "Large methods are hard to read, test, and maintain.",
                        "Extract smaller methods to improve readability."
                ));
            }
        });
    }

    private boolean isJavaFile(String path) {
        return path != null && path.endsWith(".java");
    }
}
