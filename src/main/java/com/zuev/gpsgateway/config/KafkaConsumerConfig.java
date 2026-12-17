package com.zuev.gpsgateway.config;

import com.zuev.gpsgateway.converter.CommandMessageConverter;
import com.zuev.gpsgateway.properties.KafkaProperties;
import io.confluent.kafka.serializers.KafkaAvroDeserializer;
import lombok.RequiredArgsConstructor;
import org.apache.avro.generic.GenericRecord;
import org.apache.kafka.common.serialization.LongDeserializer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.annotation.EnableKafka;
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory;
import org.springframework.kafka.core.DefaultKafkaConsumerFactory;
import org.springframework.kafka.listener.DefaultErrorHandler;

import java.util.Map;

import static io.confluent.kafka.serializers.AbstractKafkaSchemaSerDeConfig.SCHEMA_REGISTRY_URL_CONFIG;
import static org.apache.kafka.clients.consumer.ConsumerConfig.AUTO_OFFSET_RESET_CONFIG;
import static org.apache.kafka.clients.consumer.ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG;
import static org.apache.kafka.clients.consumer.ConsumerConfig.ENABLE_AUTO_COMMIT_CONFIG;
import static org.apache.kafka.clients.consumer.ConsumerConfig.GROUP_ID_CONFIG;
import static org.apache.kafka.clients.consumer.ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG;
import static org.apache.kafka.clients.consumer.ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG;
import static org.springframework.kafka.listener.ContainerProperties.AckMode.MANUAL;

@EnableKafka
@Configuration
@RequiredArgsConstructor
public class KafkaConsumerConfig {
    private final KafkaProperties properties;
    private final CommandMessageConverter commandMessageConverter;

    @Bean
    public ConcurrentKafkaListenerContainerFactory<Long, GenericRecord> commandKafkaListenerContainerFactory() {
        var factory = new ConcurrentKafkaListenerContainerFactory<Long, GenericRecord>();
        factory.setConsumerFactory(new DefaultKafkaConsumerFactory<>(Map.of(
                BOOTSTRAP_SERVERS_CONFIG, properties.bootstrapServers(),
                GROUP_ID_CONFIG, properties.consumers().commands().groupId(),
                KEY_DESERIALIZER_CLASS_CONFIG, LongDeserializer.class,
                VALUE_DESERIALIZER_CLASS_CONFIG, KafkaAvroDeserializer.class,
                SCHEMA_REGISTRY_URL_CONFIG, properties.schemaRegistryUrl(),
                ENABLE_AUTO_COMMIT_CONFIG, false,
                AUTO_OFFSET_RESET_CONFIG, "latest"
        )));
        factory.setRecordMessageConverter(commandMessageConverter);
        factory.setAutoStartup(properties.consumers().commands().enabled());
        factory.getContainerProperties().setAckMode(MANUAL);
        factory.getContainerProperties().setAsyncAcks(true);
        DefaultErrorHandler errorHandler = new DefaultErrorHandler();
        errorHandler.addNotRetryableExceptions(IllegalArgumentException.class);
        factory.setCommonErrorHandler(errorHandler);
        return factory;
    }
}
