package com.zuev.gpsgateway.config;

import com.zuev.gpsgateway.model.Message;
import com.zuev.gpsgateway.properties.KafkaProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;

import java.util.Map;

import static io.confluent.kafka.serializers.AbstractKafkaSchemaSerDeConfig.SCHEMA_REFLECTION_CONFIG;
import static io.confluent.kafka.serializers.AbstractKafkaSchemaSerDeConfig.SCHEMA_REGISTRY_URL_CONFIG;
import static io.confluent.kafka.serializers.KafkaAvroSerializerConfig.AVRO_REFLECTION_ALLOW_NULL_CONFIG;
import static org.apache.kafka.clients.producer.ProducerConfig.*;

@Configuration
@RequiredArgsConstructor
public class KafkaProducerConfig {
    private final KafkaProperties properties;

    @Bean
    public KafkaTemplate<Long, Message> messageKafkaTemplate() {
        return new KafkaTemplate<>(
                new DefaultKafkaProducerFactory<>(
                        Map.of(
                                BOOTSTRAP_SERVERS_CONFIG, properties.bootstrapServers(),
                                SCHEMA_REGISTRY_URL_CONFIG, properties.schemaRegistryUrl(),
                                KEY_SERIALIZER_CLASS_CONFIG, properties.producers().messages().keySerializer(),
                                VALUE_SERIALIZER_CLASS_CONFIG, properties.producers().messages().valueSerializer(),
                                AVRO_REFLECTION_ALLOW_NULL_CONFIG, true,
                                SCHEMA_REFLECTION_CONFIG, true
                        )
                )
        );
    }
}
