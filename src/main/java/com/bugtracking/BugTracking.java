package com.bugtracking;

import org.modelmapper.ModelMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

@SpringBootApplication // Marks this class as the main Spring Boot application
public class BugTracking {

	// Logger for tracking application startup and runtime events
	private static final Logger logger = LoggerFactory.getLogger(BugTracking.class);

	// Main method to launch the Spring Boot application
	public static void main(String[] args) {
		// Load environment variables from .env file
		io.github.cdimascio.dotenv.Dotenv dotenv = io.github.cdimascio.dotenv.Dotenv.configure().ignoreIfMissing().load();
		dotenv.entries().forEach(entry -> System.setProperty(entry.getKey(), entry.getValue()));
		
		logger.info("Starting Application...");
		SpringApplication.run(BugTracking.class, args);
		logger.info("Application started successfully.");
		System.out.println("WELCOME..");
	}

	// Bean definition for ModelMapper to enable DTO-entity mapping
	@Bean
	public ModelMapper getModelMapper() {
		return new ModelMapper();
	}
}