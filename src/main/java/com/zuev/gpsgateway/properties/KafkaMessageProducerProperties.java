package com.zuev.gpsgateway.properties;

import org.apache.kafka.common.serialization.Serializer;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("kafka.producers.messages")
public record KafkaMessageProducerProperties(Class<? extends Serializer<?>> keySerializer,
                                             Class<? extends Serializer<?>> valueSerializer) {
}
