package com.zuev.gpsgateway.server;

import com.zuev.gpsgateway.config.GpsServerProperties;
import io.netty.channel.EventLoopGroup;
import org.junit.jupiter.api.Test;

import java.util.stream.StreamSupport;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public final class ServerEventLoopGroupsTest {

    @Test
    public void eventLoopGroupsShouldBeCreatedAndClosed() {
        ServerEventLoopGroups groups = new ServerEventLoopGroups(new GpsServerProperties(1, 2, null));
        try (groups) {
            assertEquals(1, countEventLoops(groups.getBoss()));
            assertEquals(2, countEventLoops(groups.getWorker()));
        }
        assertTrue(groups.getBoss().isTerminated());
        assertTrue(groups.getWorker().isTerminated());
    }

    private long countEventLoops(EventLoopGroup group) {
        return StreamSupport.stream(group.spliterator(), false).count();
    }
}
