package com.subtracker.api;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

/**
 * Main entry point for the Sub-Tracker API application.
 * 
 * This is a subscription management backend designed with multi-tenancy readiness.
 * 
 * @author Sub-Tracker Team
 * @version 1.0.0
 */
@SpringBootApplication
@EnableJpaAuditing
public class SubTrackerApiApplication {

    public static void main(String[] args) {
        SpringApplication.run(SubTrackerApiApplication.class, args);
    }
}
