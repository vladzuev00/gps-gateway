package com.zuev.gpsgateway.properties;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

@ConfigurationProperties("gps-server")
public record GpsServerProperties(int bossEventLoopCount,
                                  int workerEventLoopCount,
                                  ProtocolsProperties protocols) {

    public record ProtocolsProperties(ProtocolProperties mango, ProtocolProperties cherry, ProtocolProperties lime) {
    }

    public record ProtocolProperties(int port, Duration readTimeout) {
    }
}
