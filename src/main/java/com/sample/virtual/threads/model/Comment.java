package com.sample.virtual.threads.model;

/**
 * Represents a comment on a blog post retrieved from the JSONPlaceholder API.
 *
 * @param id     unique identifier of the comment
 * @param postId identifier of the post this comment belongs to
 * @param name   display name of the commenter
 * @param email  email address of the commenter
 * @param body   text content of the comment
 */
public record Comment(int id, int postId, String name, String email, String body) {}
