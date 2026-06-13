package com.sample.virtual.threads.model;

import java.util.List;

/**
 * Aggregated view of a single post combining the author's username, post details,
 * and a flattened list of its comments.
 *
 * @param username display name of the post's author
 * @param post     condensed post metadata
 * @param comments list of comment summaries attached to the post
 */
public record PostSummary(String username, PostDetail post, List<CommentDetail> comments) {

    /**
     * Condensed representation of a post's core fields.
     *
     * @param id    unique identifier of the post
     * @param title title of the post
     * @param body  full text content of the post
     */
    public record PostDetail(int id, String title, String body) {}

    /**
     * Condensed representation of a single comment.
     *
     * @param name  display name of the commenter
     * @param email email address of the commenter
     * @param body  text content of the comment
     */
    public record CommentDetail(String name, String email, String body) {}
}
