package com.codereview.agent.repo;

import com.codereview.agent.core.exception.CodeReviewException;
import org.eclipse.jgit.api.Git;
import org.eclipse.jgit.api.errors.GitAPIException;
import org.eclipse.jgit.transport.UsernamePasswordCredentialsProvider;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;

@Service
public class JGitService {

    private static final Logger log = LoggerFactory.getLogger(JGitService.class);

    private final GitHubProperties properties;

    public JGitService(GitHubProperties properties) {
        this.properties = properties;
    }

    public Path cloneRepository(String owner, String repository, String branch, Path workspace) {
        String cloneUrl = "https://github.com/" + owner + "/" + repository + ".git";
        Path target = workspace.resolve(owner).resolve(repository);

        try {
            if (Files.exists(target)) {
                log.info("Deleting existing workspace: {}", target);
                deleteDirectory(target);
            }

            log.info("Cloning {} branch {} into {}", cloneUrl, branch, target);
            try (Git git = Git.cloneRepository()
                    .setURI(cloneUrl)
                    .setDirectory(target.toFile())
                    .setBranch(branch)
                    .setCredentialsProvider(buildCredentials())
                    .call()) {
                log.info("Clone completed: {}", git.getRepository().getDirectory());
            }

            return target;
        } catch (GitAPIException e) {
            throw new CodeReviewException("Failed to clone repository " + cloneUrl + " branch " + branch, e);
        }
    }

    private UsernamePasswordCredentialsProvider buildCredentials() {
        String token = properties.getToken();
        if (token != null && !token.isBlank()) {
            return new UsernamePasswordCredentialsProvider(token, "");
        }
        return null;
    }

    private void deleteDirectory(Path directory) {
        try (var paths = Files.walk(directory)) {
            paths.sorted(Comparator.reverseOrder())
                    .forEach(path -> {
                        try {
                            path.toFile().setWritable(true);
                            Files.delete(path);
                        } catch (IOException e) {
                            throw new CodeReviewException("Failed to delete " + path, e);
                        }
                    });
        } catch (IOException e) {
            throw new CodeReviewException("Failed to walk directory " + directory, e);
        }
    }
}
