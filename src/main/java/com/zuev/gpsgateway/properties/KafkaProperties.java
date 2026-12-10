package com.zuev.gpsgateway.properties;

import org.apache.kafka.common.serialization.Serializer;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.Name;

import java.util.List;

@ConfigurationProperties("kafka")
public record KafkaProperties(List<String> bootstrapServers,
                              String schemaRegistryUrl,
                              @Name("producers.messages") KafkaMessageProducerProperties messageProducer) {

    public record KafkaMessageProducerProperties(Class<? extends Serializer<?>> keySerializer,
                                                 Class<? extends Serializer<?>> valueSerializer) {
    }
}
