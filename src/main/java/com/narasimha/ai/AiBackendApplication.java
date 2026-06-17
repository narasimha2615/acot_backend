package com.narasimha.ai;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Main entry point for the AI Backend application.
 * Spring Boot auto-configures all components via component scanning.
 */
@SpringBootApplication
@EnableScheduling
public class AiBackendApplication {

    public static void main(String[] args) {
        SpringApplication.run(AiBackendApplication.class, args);
    }
}
