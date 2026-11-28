/*
 * Banana Game – BananaGameApplication.java
 * The starting point of the backend. Run this file to start the server on port 8080.
 *
 * CIS046-3 Software for Enterprise
 * Code written with help from Claude (AI assistant, Anthropic) and reviewed by the student.
 */
package com.bananagame;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class BananaGameApplication {

    public static void main(String[] args) {
        SpringApplication.run(BananaGameApplication.class, args);
    }
}
