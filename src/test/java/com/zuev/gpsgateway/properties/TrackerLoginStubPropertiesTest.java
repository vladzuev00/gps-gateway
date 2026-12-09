package com.zuev.gpsgateway.properties;

import com.zuev.gpsgateway.properties.TrackerLoginStubProperties.Tracker;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
public final class TrackerLoginStubPropertiesTest {

    @Autowired
    private TrackerLoginStubProperties properties;

    @Test
    public void propertiesShouldBeCreated() {
        TrackerLoginStubProperties expected = new TrackerLoginStubProperties(
                List.of(
                        new Tracker(1L, "000000000000001", null),
                        new Tracker(2L, "000000000000002", "pass")
                )
        );
        assertEquals(expected, properties);
    }
}
