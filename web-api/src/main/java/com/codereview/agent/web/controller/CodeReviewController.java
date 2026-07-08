package com.codereview.agent.web.controller;

import com.codereview.agent.core.model.CodeReview;
import com.codereview.agent.core.model.CodeReviewRequest;
import com.codereview.agent.web.service.ReviewOrchestratorService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/reviews")
public class CodeReviewController {

    private final ReviewOrchestratorService orchestratorService;

    public CodeReviewController(ReviewOrchestratorService orchestratorService) {
        this.orchestratorService = orchestratorService;
    }

    @PostMapping
    public ResponseEntity<CodeReview> triggerReview(@Valid @RequestBody CodeReviewRequest request) {
        CodeReview review = orchestratorService.review(request);
        return ResponseEntity.accepted().body(review);
    }
}
