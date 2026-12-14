package com.bit235.wiki;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Entry point of the BIT235 Wiki application.
 *
 * <p>Run this class (or "mvn spring-boot:run") and open http://localhost:8080</p>
 */
@SpringBootApplication
public class WikiApplication {

    public static void main(String[] args) {
        SpringApplication.run(WikiApplication.class, args);
    }
}