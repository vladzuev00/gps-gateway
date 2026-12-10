package com.zuev.gpsgateway.config;

import com.zuev.gpsgateway.model.Message;
import com.zuev.gpsgateway.properties.KafkaProperties;
import com.zuev.gpsgateway.properties.KafkaProperties.Producer;
import com.zuev.gpsgateway.properties.KafkaProperties.Producers;
import io.confluent.kafka.serializers.KafkaAvroSerializer;
import org.apache.kafka.common.serialization.LongSerializer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.core.KafkaTemplate;

import java.util.List;
import java.util.Map;

import static io.confluent.kafka.serializers.AbstractKafkaSchemaSerDeConfig.SCHEMA_REFLECTION_CONFIG;
import static io.confluent.kafka.serializers.AbstractKafkaSchemaSerDeConfig.SCHEMA_REGISTRY_URL_CONFIG;
import static io.confluent.kafka.serializers.KafkaAvroSerializerConfig.AVRO_REFLECTION_ALLOW_NULL_CONFIG;
import static org.apache.kafka.clients.producer.ProducerConfig.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public final class KafkaProducerConfigTest {

    @Mock
    private KafkaProperties mockedProperties;

    private KafkaProducerConfig config;

    @BeforeEach
    public void initializeConfig() {
        config = new KafkaProducerConfig(mockedProperties);
    }

    @Test
    public void messageKafkaTemplateShouldBeCreated() {
        when(mockedProperties.bootstrapServers())
                .thenReturn(List.of("kafka-1:9092", "kafka-2:9092"));
        when(mockedProperties.schemaRegistryUrl())
                .thenReturn("http://schema-registry:8081");
        when(mockedProperties.producers())
                .thenReturn(new Producers(new Producer(LongSerializer.class, KafkaAvroSerializer.class)));

        KafkaTemplate<Long, Message> actual = config.messageKafkaTemplate();
        assertNotNull(actual);
        Map<String, Object> actualConfigurationProperties = actual.getProducerFactory().getConfigurationProperties();
        Map<String, Object> expectedConfigurationProperties = Map.of(
                BOOTSTRAP_SERVERS_CONFIG, List.of("kafka-1:9092", "kafka-2:9092"),
                SCHEMA_REGISTRY_URL_CONFIG, "http://schema-registry:8081",
                KEY_SERIALIZER_CLASS_CONFIG, LongSerializer.class,
                VALUE_SERIALIZER_CLASS_CONFIG, KafkaAvroSerializer.class,
                AVRO_REFLECTION_ALLOW_NULL_CONFIG, true,
                SCHEMA_REFLECTION_CONFIG, true
        );
        assertEquals(expectedConfigurationProperties, actualConfigurationProperties);
    }
}
