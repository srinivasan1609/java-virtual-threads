package com.sample.virtual.threads.model;

/**
 * Represents a blog post retrieved from the JSONPlaceholder API.
 *
 * @param id     unique identifier of the post
 * @param userId identifier of the user who authored the post
 * @param title  title of the post
 * @param body   full text content of the post
 */
public record Post(int id, int userId, String title, String body) {}
