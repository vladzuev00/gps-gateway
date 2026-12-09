package com.zuev.gpsgateway.properties;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("kafka.topics")
public record KafkaTopicsProperties(String messages) {
}
