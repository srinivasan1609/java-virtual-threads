package com.sample.virtual.threads.controller;

import com.sample.virtual.threads.model.ApiResponse;
import com.sample.virtual.threads.service.PostOrchestrator;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST controller exposing endpoints to compare post-enrichment performance
 * between platform (OS) threads and Java virtual threads.
 */
@RestController
@RequestMapping("/api/posts")
public class PostController {

    private final PostOrchestrator orchestrator;

    /**
     * Constructs the controller with the required orchestration service.
     *
     * @param orchestrator service responsible for fetching and enriching posts
     */
    public PostController(PostOrchestrator orchestrator) {
        this.orchestrator = orchestrator;
    }

    /**
     * Handles {@code GET /api/posts/normal}.
     * Fetches and enriches all posts using a fixed pool of platform (OS) threads.
     *
     * @return {@link ApiResponse} containing enriched posts and the time taken with platform threads
     */
    @GetMapping("/normal")
    public ApiResponse normal() {
        return orchestrator.runWithPlatformThreads();
    }

    /**
     * Handles {@code GET /api/posts/virtual}.
     * Fetches and enriches all posts using Java virtual threads for higher concurrency.
     *
     * @return {@link ApiResponse} containing enriched posts and the time taken with virtual threads
     */
    @GetMapping("/virtual")
    public ApiResponse virtual() {
        return orchestrator.runWithVirtualThreads();
    }
}
