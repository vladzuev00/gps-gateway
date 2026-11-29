package com.zuev.gpsgateway.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

@ConfigurationProperties("protocols")
public record ProtocolsProperties(ProtocolProperties cherry, ProtocolProperties lime, ProtocolProperties mango) {

    public record ProtocolProperties(int port, Duration readTimeout) {
    }
}
