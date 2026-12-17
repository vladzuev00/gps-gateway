package com.zuev.gpsgateway.properties;

import com.zuev.gpsgateway.base.AbstractSpringBootTest;
import com.zuev.gpsgateway.properties.KafkaProperties.Consumer;
import com.zuev.gpsgateway.properties.KafkaProperties.Consumers;
import com.zuev.gpsgateway.properties.KafkaProperties.Producer;
import com.zuev.gpsgateway.properties.KafkaProperties.Producers;
import com.zuev.gpsgateway.properties.KafkaProperties.Topics;
import io.confluent.kafka.serializers.KafkaAvroSerializer;
import org.apache.kafka.common.serialization.LongSerializer;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.TestPropertySource;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SuppressWarnings("SpringBootApplicationProperties")
@TestPropertySource(
        properties = {
                "KAFKA_BOOTSTRAP_SERVERS=kafka-1:9092,kafka-2:9092",
                "KAFKA_SCHEMA_REGISTRY_URL=http://schema-registry:8081"
        }
)
public final class KafkaPropertiesTest extends AbstractSpringBootTest {

    @Autowired
    private KafkaProperties properties;

    @Test
    public void propertiesShouldBeCreated() {
        KafkaProperties expected = new KafkaProperties(
                List.of("kafka-1:9092", "kafka-2:9092"),
                "http://schema-registry:8081",
                new Topics("tracker.messages.raw", "tracker.commands"),
                new Producers(new Producer(LongSerializer.class, KafkaAvroSerializer.class)),
                new Consumers(new Consumer(false, "gps-gateway-commands-test"))
        );
        assertEquals(expected, properties);
    }
}
