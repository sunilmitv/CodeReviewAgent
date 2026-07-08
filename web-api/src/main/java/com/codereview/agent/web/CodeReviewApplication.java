package com.codereview.agent.web;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

@SpringBootApplication
@ComponentScan(basePackages = {
        "com.codereview.agent.core.config",
        "com.codereview.agent.repo",
        "com.codereview.agent.analysis",
        "com.codereview.agent.ai",
        "com.codereview.agent.report",
        "com.codereview.agent.web"
})
public class CodeReviewApplication {

    public static void main(String[] args) {
        SpringApplication.run(CodeReviewApplication.class, args);
    }
}
