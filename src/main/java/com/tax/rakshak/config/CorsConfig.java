package com.tax.rakshak.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;

/**
 * CORS Configuration for React Frontend
 */
@Configuration
public class CorsConfig {

    /**
     * Configure CORS for React frontend running on port 3000
     */
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        
              // Allow React frontend origins (Vite runs on 5173, CRA on 3000)
              configuration.setAllowedOrigins(Arrays.asList(
                "http://localhost:3000",
                "http://localhost:5173",  // ADDED: Vite default port
                "http://127.0.0.1:3000",
                "http://127.0.0.1:5173",   // ADDED: Vite default port
                "https://localhost:3000",
                "https://localhost:5173"   // ADDED: Vite default port
        ));
        
        // Allow all HTTP methods
        configuration.setAllowedMethods(Arrays.asList(
                "GET", "POST", "PUT", "DELETE", "PATCH", "OPTIONS"
        ));
        
          // Allow all headers (including custom ones)
          configuration.setAllowedHeaders(Arrays.asList(
                "Authorization",
                "Content-Type",
                "Accept",
                "Origin",
                "Access-Control-Request-Method",
                "Access-Control-Request-Headers",
                "X-Requested-With",
                "X-XSRF-TOKEN",      // ADDED: CSRF token header
                "X-User-Id"          // ADDED: User ID header for impersonation protection
        ));
        
          // Expose headers that frontend can access
          configuration.setExposedHeaders(Arrays.asList(
                "Authorization",
                "Content-Disposition",
                "X-Total-Count",
                "x-xsrf-token",      // ADDED: CSRF token response header
                "retry-after"         // ADDED: Rate limit header
        ));
        
        // Allow credentials (cookies, authorization headers)
        configuration.setAllowCredentials(true);
        
        // Cache preflight response for 1 hour
        configuration.setMaxAge(3600L);
        
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        
        return source;
    }
}

