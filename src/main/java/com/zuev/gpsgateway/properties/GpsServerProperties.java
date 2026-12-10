package com.zuev.gpsgateway.properties;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

@ConfigurationProperties("gps-server")
public record GpsServerProperties(int bossEventLoopCount, int workerEventLoopCount, Protocols protocols) {

    public record Protocols(Protocol mango, Protocol cherry, Protocol lime) {
    }

    public record Protocol(int port, Duration readTimeout) {
    }
}
