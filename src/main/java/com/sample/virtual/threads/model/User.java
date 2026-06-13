package com.sample.virtual.threads.model;

/**
 * Represents a user retrieved from the JSONPlaceholder API.
 *
 * @param id       unique identifier of the user
 * @param name     full display name of the user
 * @param username login handle of the user
 * @param email    email address of the user
 */
public record User(int id, String name, String username, String email) {}
