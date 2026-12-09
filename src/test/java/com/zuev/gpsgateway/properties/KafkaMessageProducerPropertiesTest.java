package com.zuev.gpsgateway.properties;

import com.zuev.gpsgateway.base.AbstractSpringBootTest;
import io.confluent.kafka.serializers.KafkaAvroSerializer;
import org.apache.kafka.common.serialization.LongSerializer;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import static org.junit.jupiter.api.Assertions.assertEquals;

public final class KafkaMessageProducerPropertiesTest extends AbstractSpringBootTest {

    @Autowired
    private KafkaMessageProducerProperties properties;

    @Test
    public void propertiesShouldBeCreated() {
        var expected = new KafkaMessageProducerProperties(LongSerializer.class, KafkaAvroSerializer.class);
        assertEquals(expected, properties);
    }
}
