package com.zuev.gpsgateway.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.ExecutorService;

import static java.util.concurrent.Executors.newVirtualThreadPerTaskExecutor;

@Configuration
public class MessagePublishingConfig {

    @Bean(destroyMethod = "close")
    public ExecutorService messagePublishExecutor() {
        return newVirtualThreadPerTaskExecutor();
    }
}
