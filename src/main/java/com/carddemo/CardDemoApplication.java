package com.carddemo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.batch.core.configuration.annotation.EnableBatchProcessing;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Main Spring Boot Application class for CardDemo
 * Modernized from mainframe COBOL application
 */
@SpringBootApplication
@EnableBatchProcessing
@EnableScheduling
public class CardDemoApplication {

    public static void main(String[] args) {
        SpringApplication.run(CardDemoApplication.class, args);
    }
}