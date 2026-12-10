package com.zuev.gpsgateway.properties;

import org.apache.kafka.common.serialization.Serializer;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;

@ConfigurationProperties("kafka")
public record KafkaProperties(List<String> bootstrapServers,
                              String schemaRegistryUrl,
                              Topics topics,
                              Producers producers) {

    public record Topics(String messages) {
    }

    public record Producers(Producer messages) {
    }

    public record Producer(Class<? extends Serializer<?>> keySerializer,
                           Class<? extends Serializer<?>> valueSerializer) {
    }
}
