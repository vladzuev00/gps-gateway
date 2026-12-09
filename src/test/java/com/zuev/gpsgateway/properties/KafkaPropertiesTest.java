package com.zuev.gpsgateway.properties;

import com.zuev.gpsgateway.base.AbstractSpringBootTest;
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
        var expected = new KafkaProperties(List.of("kafka-1:9092", "kafka-2:9092"), "http://schema-registry:8081");
        assertEquals(expected, properties);
    }
}
