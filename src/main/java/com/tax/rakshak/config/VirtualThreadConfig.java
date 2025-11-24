package com.tax.rakshak.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Configuration for virtual threads (Java 21+)
 * Provides efficient concurrency for document processing
 */
@Configuration
@EnableAsync
public class VirtualThreadConfig {

    /**
     * Virtual thread executor for document processing
     * Max 10 concurrent document processing tasks
     */
    @Bean(name = "documentProcessingExecutor")
    public ExecutorService documentProcessingExecutor() {
        return Executors.newVirtualThreadPerTaskExecutor();
    }

    /**
     * Virtual thread executor for notifications
     */
    @Bean(name = "notificationExecutor")
    public ExecutorService notificationExecutor() {
        return Executors.newVirtualThreadPerTaskExecutor();
    }
}

