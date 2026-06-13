package com.sample.virtual.threads;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class VirtualThreadsApplication {

	/**
	 * Application entry point. Bootstraps the Spring context and starts the embedded server.
	 *
	 * @param args command-line arguments forwarded to Spring Boot
	 */
	public static void main(String[] args) {
		SpringApplication.run(VirtualThreadsApplication.class, args);
	}

}
