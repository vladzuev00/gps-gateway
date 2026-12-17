package com.zuev.gpsgateway.config;

import com.zuev.gpsgateway.converter.CommandMessageConverter;
import com.zuev.gpsgateway.properties.KafkaProperties;
import com.zuev.gpsgateway.properties.KafkaProperties.Consumer;
import com.zuev.gpsgateway.properties.KafkaProperties.Consumers;
import io.confluent.kafka.serializers.KafkaAvroDeserializer;
import org.apache.kafka.common.serialization.LongDeserializer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Map;

import static io.confluent.kafka.serializers.AbstractKafkaSchemaSerDeConfig.SCHEMA_REGISTRY_URL_CONFIG;
import static org.apache.kafka.clients.consumer.ConsumerConfig.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;
import static org.springframework.kafka.listener.ContainerProperties.AckMode.MANUAL;

@ExtendWith(MockitoExtension.class)
public final class KafkaConsumerConfigTest {

    @Mock
    private KafkaProperties mockedProperties;

    @Test
    public void gatewaysShouldUseSeparateConsumerGroups() {
        when(mockedProperties.bootstrapServers()).thenReturn(List.of("kafka:9092"));
        when(mockedProperties.schemaRegistryUrl()).thenReturn("http://schema-registry:8081");
        when(mockedProperties.consumers()).thenReturn(
                new Consumers(new Consumer(false, "gps-gateway-commands-first")),
                new Consumers(new Consumer(false, "gps-gateway-commands-second"))
        );
        KafkaConsumerConfig config = new KafkaConsumerConfig(mockedProperties, new CommandMessageConverter());

        var firstFactory = config.commandKafkaListenerContainerFactory();
        var secondFactory = config.commandKafkaListenerContainerFactory();

        assertEquals(Map.of(
                BOOTSTRAP_SERVERS_CONFIG, List.of("kafka:9092"),
                GROUP_ID_CONFIG, "gps-gateway-commands-first",
                KEY_DESERIALIZER_CLASS_CONFIG, LongDeserializer.class,
                VALUE_DESERIALIZER_CLASS_CONFIG, KafkaAvroDeserializer.class,
                SCHEMA_REGISTRY_URL_CONFIG, "http://schema-registry:8081",
                ENABLE_AUTO_COMMIT_CONFIG, false,
                AUTO_OFFSET_RESET_CONFIG, "latest"
        ), firstFactory.getConsumerFactory().getConfigurationProperties());
        assertEquals("gps-gateway-commands-second",
                secondFactory.getConsumerFactory().getConfigurationProperties().get(GROUP_ID_CONFIG));
        assertEquals(MANUAL, firstFactory.getContainerProperties().getAckMode());
        assertTrue(firstFactory.getContainerProperties().isAsyncAcks());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "gps-gateway-commands-${GPS_GATEWAY_INSTANCE_ID}"})
    public void enabledConsumerShouldRequireResolvedGroupId(String givenGroupId) {
        assertThrows(IllegalArgumentException.class, () -> new Consumer(true, givenGroupId));
    }
}
