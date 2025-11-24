package com.tax.rakshak.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Redirect root and common paths to Swagger UI
 */
@Controller
public class SwaggerRedirectController {

    /**
     * Redirect root to Swagger UI
     */
    @GetMapping("/")
    public String redirectRootToSwagger() {
        return "redirect:/swagger-ui.html";
    }

    /**
     * Redirect /docs to Swagger UI
     */
    @GetMapping("/docs")
    public String redirectDocsToSwagger() {
        return "redirect:/swagger-ui.html";
    }

    /**
     * Redirect /api-docs to Swagger UI
     */
    @GetMapping("/api-docs")
    public String redirectApiDocsToSwagger() {
        return "redirect:/swagger-ui.html";
    }
}

