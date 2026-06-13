package com.sample.virtual.threads.model;

import java.util.List;

/**
 * Top-level response returned by the REST endpoints, summarising the thread strategy used,
 * elapsed time, and the enriched post results.
 *
 * @param threadType  label identifying the executor strategy used ({@code "PLATFORM"} or {@code "VIRTUAL"})
 * @param timeTakenMs wall-clock time in milliseconds taken to fetch and enrich all posts
 * @param count       total number of enriched posts returned
 * @param results     list of enriched post summaries
 */
public record ApiResponse(String threadType, long timeTakenMs, int count, List<PostSummary> results) {}
