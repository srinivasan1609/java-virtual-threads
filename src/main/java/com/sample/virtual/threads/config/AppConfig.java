package com.sample.virtual.threads.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Configuration
public class AppConfig {

    /**
     * Creates a pre-configured {@link RestClient} targeting the JSONPlaceholder API base URL.
     *
     * @param builder Spring-managed builder used to construct the client
     * @return a {@code RestClient} with {@code https://jsonplaceholder.typicode.com} as its base URL
     */
    @Bean
    public RestClient jsonPlaceholderClient(RestClient.Builder builder) {
        return builder
                .baseUrl("https://jsonplaceholder.typicode.com")
                .build();
    }

    /**
     * Provides a fixed-size platform (OS) thread pool with 10 threads for baseline comparison.
     * The bean is shut down gracefully when the Spring context closes.
     *
     * @return an {@link ExecutorService} backed by 10 platform threads
     */
    @Bean(name = "platformExecutor", destroyMethod = "shutdown")
    public ExecutorService platformExecutor() {
        return Executors.newFixedThreadPool(10);
    }

    /**
     * Provides a virtual-thread-per-task executor for high-concurrency, low-overhead processing.
     * Each submitted task runs on its own lightweight virtual thread.
     * The bean is shut down gracefully when the Spring context closes.
     *
     * @return an {@link ExecutorService} that spawns a new virtual thread for every task
     */
    @Bean(name = "virtualExecutor", destroyMethod = "shutdown")
    public ExecutorService virtualExecutor() {
        return Executors.newVirtualThreadPerTaskExecutor();
    }
}
