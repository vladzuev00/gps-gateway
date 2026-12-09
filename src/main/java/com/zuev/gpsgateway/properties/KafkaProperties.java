package com.zuev.gpsgateway.properties;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;

@ConfigurationProperties("kafka")
public record KafkaProperties(List<String> bootstrapServers, String schemaRegistryUrl) {
}
