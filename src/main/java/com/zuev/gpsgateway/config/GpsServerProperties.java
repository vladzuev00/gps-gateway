package com.zuev.gpsgateway.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

@ConfigurationProperties("gps-server")
public record GpsServerProperties(int bossEventLoopCount,
                                  int workerEventLoopCount,
                                  ProtocolsProperties protocols) {

    public record ProtocolsProperties(ProtocolProperties cherry, ProtocolProperties lime, ProtocolProperties mango) {
    }

    public record ProtocolProperties(int port, Duration readTimeout) {
    }
}
