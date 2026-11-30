package com.zuev.gpsgateway.server;

import com.zuev.gpsgateway.config.GpsServerProperties;
import org.junit.jupiter.api.Test;

import java.util.stream.StreamSupport;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public final class ServerEventLoopGroupsTest {

    @Test
    public void eventLoopGroupsShouldBeCreatedAndShutdownGracefully() {
        GpsServerProperties givenProperties = new GpsServerProperties(1, 2, null);
        ServerEventLoopGroups eventLoopGroups = new ServerEventLoopGroups(givenProperties);

        try {
            assertEquals(1, countEventLoops(eventLoopGroups.getBoss()));
            assertEquals(2, countEventLoops(eventLoopGroups.getWorker()));
        } finally {
            eventLoopGroups.shutdownGracefullySync();
        }

        assertTrue(eventLoopGroups.getBoss().isTerminated());
        assertTrue(eventLoopGroups.getWorker().isTerminated());
    }

    private long countEventLoops(Iterable<?> eventLoops) {
        return StreamSupport.stream(eventLoops.spliterator(), false).count();
    }
}
