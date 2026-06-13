package com.sample.virtual.threads.service;

import com.sample.virtual.threads.model.Comment;
import com.sample.virtual.threads.model.Post;
import com.sample.virtual.threads.model.User;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.List;

/**
 * Thin HTTP client wrapping the JSONPlaceholder REST API.
 * All methods are synchronous and block the calling thread until the response arrives.
 */
@Service
public class ExternalApiService {

    private final RestClient client;

    /**
     * Constructs the service with the pre-configured JSONPlaceholder {@link RestClient}.
     *
     * @param jsonPlaceholderClient the REST client bean targeting the JSONPlaceholder base URL
     */
    public ExternalApiService(RestClient jsonPlaceholderClient) {
        this.client = jsonPlaceholderClient;
    }

    /**
     * Retrieves all posts from the remote API.
     *
     * @return list of all available {@link Post} objects; never {@code null}
     */
    public List<Post> fetchAllPosts() {
        return client.get()
                .uri("/posts")
                .retrieve()
                .body(new ParameterizedTypeReference<>() {});
    }

    /**
     * Retrieves a single user by their identifier.
     *
     * @param userId the unique identifier of the user to fetch
     * @return the {@link User} matching the given {@code userId}
     */
    public User fetchUser(int userId) {
        return client.get()
                .uri("/users/{id}", userId)
                .retrieve()
                .body(User.class);
    }

    /**
     * Retrieves all comments associated with a specific post.
     *
     * @param postId the unique identifier of the post whose comments are to be fetched
     * @return list of {@link Comment} objects for the given post; never {@code null}
     */
    public List<Comment> fetchComments(int postId) {
        return client.get()
                .uri("/comments?postId={id}", postId)
                .retrieve()
                .body(new ParameterizedTypeReference<>() {});
    }
}
