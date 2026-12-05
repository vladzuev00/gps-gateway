package com.zuev.gpsgateway.properties;

import com.zuev.gpsgateway.properties.GpsServerProperties.ProtocolProperties;
import com.zuev.gpsgateway.properties.GpsServerProperties.ProtocolsProperties;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static java.time.Duration.ofSeconds;
import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
public final class GpsServerPropertiesTest {

    @Autowired
    private GpsServerProperties properties;

    @Test
    public void propertiesShouldBeCreated() {
        GpsServerProperties expected = new GpsServerProperties(
                1,
                2,
                new ProtocolsProperties(
                        new ProtocolProperties(1, ofSeconds(1)),
                        new ProtocolProperties(2, ofSeconds(2)),
                        new ProtocolProperties(3, ofSeconds(3))
                )
        );
        assertEquals(expected, properties);
    }
}
