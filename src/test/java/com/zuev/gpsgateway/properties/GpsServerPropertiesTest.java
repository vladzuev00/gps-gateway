package com.zuev.gpsgateway.properties;

import com.zuev.gpsgateway.base.AbstractSpringBootTest;
import com.zuev.gpsgateway.properties.GpsServerProperties.Protocol;
import com.zuev.gpsgateway.properties.GpsServerProperties.Protocols;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import static java.time.Duration.ofSeconds;
import static org.junit.jupiter.api.Assertions.assertEquals;

public final class GpsServerPropertiesTest extends AbstractSpringBootTest {

    @Autowired
    private GpsServerProperties properties;

    @Test
    public void propertiesShouldBeCreated() {
        GpsServerProperties expected = new GpsServerProperties(
                1,
                2,
                new Protocols(
                        new Protocol(1000, ofSeconds(10)),
                        new Protocol(1001, ofSeconds(20)),
                        new Protocol(1002, ofSeconds(30))
                )
        );
        assertEquals(expected, properties);
    }
}
