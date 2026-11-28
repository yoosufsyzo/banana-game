/*
 * Banana Game – CorsConfig.java
 * INTEROPERABILITY: the frontend runs at http://127.0.0.1:5500 (Live Server) and the backend
 * at http://127.0.0.1:8080. Different ports = different "origins", so by default the browser
 * blocks the frontend from reading the backend's replies.
 *
 * CORS (Cross-Origin Resource Sharing) tells the browser which origins are allowed.
 * allowCredentials(true) lets the browser send the session cookie with each request.
 * We list the exact frontend origins: "*" (everyone) is not allowed together with cookies.
 *
 * CIS046-3 Software for Enterprise
 * Code written with help from Claude (AI assistant, Anthropic) and reviewed by the student.
 */
package com.bananagame.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class CorsConfig implements WebMvcConfigurer {

    // Comes from app.frontend-origins in application.properties
    @Value("${app.frontend-origins}")
    private String[] frontendOrigins;

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/**")
                .allowedOrigins(frontendOrigins)
                .allowedMethods("GET", "POST")
                .allowedHeaders("Content-Type")
                .allowCredentials(true);
    }
}
