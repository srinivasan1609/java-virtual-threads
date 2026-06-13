package com.sample.virtual.threads.service;

import com.sample.virtual.threads.model.ApiResponse;
import com.sample.virtual.threads.model.Comment;
import com.sample.virtual.threads.model.Post;
import com.sample.virtual.threads.model.PostSummary;
import com.sample.virtual.threads.model.PostSummary.CommentDetail;
import com.sample.virtual.threads.model.PostSummary.PostDetail;
import com.sample.virtual.threads.model.User;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;

/**
 * Orchestrates concurrent fetching and enrichment of all posts from the external API.
 * Provides two execution strategies — platform threads and virtual threads — so their
 * throughput and latency characteristics can be compared side-by-side.
 */
@Service
public class PostOrchestrator {

    private final ExternalApiService apiService;
    private final ExecutorService platformExecutor;
    private final ExecutorService virtualExecutor;

    /**
     * Constructs the orchestrator with the required API service and the two executor beans.
     *
     * @param apiService       service for making HTTP calls to the external API
     * @param platformExecutor fixed-size platform thread pool (10 threads)
     * @param virtualExecutor  virtual-thread-per-task executor
     */
    public PostOrchestrator(
            ExternalApiService apiService,
            @Qualifier("platformExecutor") ExecutorService platformExecutor,
            @Qualifier("virtualExecutor") ExecutorService virtualExecutor) {
        this.apiService = apiService;
        this.platformExecutor = platformExecutor;
        this.virtualExecutor = virtualExecutor;
    }

    /**
     * Fetches and enriches all posts using the fixed platform (OS) thread pool.
     *
     * @return {@link ApiResponse} labelled {@code "PLATFORM"} with enriched posts and elapsed time
     */
    public ApiResponse runWithPlatformThreads() {
        return enrich("PLATFORM", platformExecutor);
    }

    /**
     * Fetches and enriches all posts using the virtual-thread-per-task executor.
     *
     * @return {@link ApiResponse} labelled {@code "VIRTUAL"} with enriched posts and elapsed time
     */
    public ApiResponse runWithVirtualThreads() {
        return enrich("VIRTUAL", virtualExecutor);
    }

    /**
     * Core enrichment pipeline. Submits one {@link CompletableFuture} per post to {@code executor},
     * waits for all to complete, then assembles the final response.
     *
     * <p>Each post task runs on the target executor (platform vs virtual).
     * Inner user + comments calls use the common pool to avoid deadlock
     * when the platform pool is saturated with outer tasks.
     *
     * @param threadType human-readable label for the executor strategy (e.g. {@code "PLATFORM"})
     * @param executor   the executor used to run per-post enrichment tasks concurrently
     * @return {@link ApiResponse} with the strategy label, elapsed time, count, and enriched results
     */
    private ApiResponse enrich(String threadType, ExecutorService executor) {
        var start = System.currentTimeMillis();

        var posts = apiService.fetchAllPosts();

        var futures = posts.stream()
                .map(post -> CompletableFuture.supplyAsync(() -> enrichPost(post), executor))
                .toList();

        CompletableFuture.allOf(futures.toArray(CompletableFuture[]::new)).join();

        var results = futures.stream()
                .map(CompletableFuture::join)
                .toList();

        return new ApiResponse(threadType, System.currentTimeMillis() - start, results.size(), results);
    }

    /**
     * Enriches a single post by concurrently fetching its author and comments, then
     * combining them into a {@link PostSummary}.
     *
     * <p>User and comment fetches are fired in parallel on the common fork-join pool
     * to maximise per-post concurrency without consuming slots on the outer executor.
     *
     * @param post the post to enrich
     * @return a {@link PostSummary} containing the author's username, post details, and comments
     */
    private PostSummary enrichPost(Post post) {
        var userFuture = CompletableFuture.supplyAsync(() -> apiService.fetchUser(post.userId()));
        var commentsFuture = CompletableFuture.supplyAsync(() -> apiService.fetchComments(post.id()));

        var user = userFuture.join();
        var comments = commentsFuture.join();

        return toSummary(post, user, comments);
    }

    /**
     * Maps raw API domain objects into the flattened {@link PostSummary} view model.
     *
     * @param post     the source post
     * @param user     the author of the post
     * @param comments the list of comments on the post
     * @return a {@link PostSummary} ready to be included in the API response
     */
    private PostSummary toSummary(Post post, User user, List<Comment> comments) {
        var postDetail = new PostDetail(post.id(), post.title(), post.body());
        var commentDetails = comments.stream()
                .map(c -> new CommentDetail(c.name(), c.email(), c.body()))
                .toList();
        return new PostSummary(user.username(), postDetail, commentDetails);
    }
}
