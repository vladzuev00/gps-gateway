package com.zuev.gpsgateway.properties;

import com.zuev.gpsgateway.base.AbstractSpringBootTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import static org.junit.jupiter.api.Assertions.assertEquals;

public final class KafkaTopicsPropertiesTest extends AbstractSpringBootTest {

    @Autowired
    private KafkaTopicsProperties properties;

    @Test
    public void propertiesShouldBeCreated() {
        var expected = new KafkaTopicsProperties("tracker.messages.raw");
        assertEquals(expected, properties);
    }
}
