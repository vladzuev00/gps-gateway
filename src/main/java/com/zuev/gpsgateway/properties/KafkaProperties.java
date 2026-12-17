package com.zuev.gpsgateway.properties;

import org.apache.kafka.common.serialization.Serializer;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;

@ConfigurationProperties("kafka")
public record KafkaProperties(List<String> bootstrapServers,
                              String schemaRegistryUrl,
                              Topics topics,
                              Producers producers,
                              Consumers consumers) {

    public record Topics(String messages, String commands) {
    }

    public record Producers(Producer messages) {
    }

    public record Producer(Class<? extends Serializer<?>> keySerializer,
                           Class<? extends Serializer<?>> valueSerializer) {
    }

    public record Consumers(Consumer commands) {
    }

    public record Consumer(boolean enabled, String groupId) {

        public Consumer {
            if (enabled && (groupId == null || groupId.isBlank() || groupId.contains("${"))) {
                throw new IllegalArgumentException("Command consumer requires a unique group id for each gateway instance");
            }
        }
    }
}
