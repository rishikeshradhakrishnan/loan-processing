package com.antcapital.loan.processor.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

@Configuration
public class AsyncConfig {

    private final ProcessorProperties properties;

    public AsyncConfig(ProcessorProperties properties) {
        this.properties = properties;
    }

    @Bean(name = "publishExecutor")
    public ThreadPoolTaskExecutor publishExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        int size = properties.getAsync().getPoolSize();
        executor.setCorePoolSize(size);
        executor.setMaxPoolSize(size);
        executor.setQueueCapacity(256);
        executor.setThreadNamePrefix("publish-");
        executor.initialize();
        return executor;
    }
}
