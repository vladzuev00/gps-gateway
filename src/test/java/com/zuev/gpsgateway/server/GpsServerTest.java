package com.zuev.gpsgateway.server;

import com.zuev.gpsgateway.channelinitializer.cherry.CherryProtocolChannelInitializer;
import com.zuev.gpsgateway.channelinitializer.lime.LimeProtocolChannelInitializer;
import com.zuev.gpsgateway.channelinitializer.mango.MangoProtocolChannelInitializer;
import com.zuev.gpsgateway.config.ProtocolServerChannelConfig;
import com.zuev.gpsgateway.exception.ServerChannelCreationException;
import com.zuev.gpsgateway.properties.GpsServerProperties;
import com.zuev.gpsgateway.properties.GpsServerProperties.ProtocolProperties;
import com.zuev.gpsgateway.properties.GpsServerProperties.ProtocolsProperties;
import io.netty.channel.Channel;
import io.netty.channel.EventLoopGroup;
import io.netty.channel.ServerChannel;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.net.BindException;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;

import static java.util.Collections.disjoint;
import static java.util.stream.StreamSupport.stream;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public final class GpsServerTest {

    @Mock
    private MangoProtocolChannelInitializer mockedMangoChannelInitializer;

    @Mock
    private CherryProtocolChannelInitializer mockedCherryChannelInitializer;

    @Mock
    private LimeProtocolChannelInitializer mockedLimeChannelInitializer;

    private GpsServer server;

    @BeforeEach
    public void initializeServer() {
        server = new GpsServer(
                new GpsServerProperties(
                        1,
                        2,
                        new ProtocolsProperties(
                                new ProtocolProperties(3, null),
                                new ProtocolProperties(4, null),
                                new ProtocolProperties(5, null)
                        )
                ),
                List.of(
                        new ProtocolServerChannelConfig("Mango", 3, mockedMangoChannelInitializer),
                        new ProtocolServerChannelConfig("Cherry", 4, mockedCherryChannelInitializer),
                        new ProtocolServerChannelConfig("Lime", 5, mockedLimeChannelInitializer)
                )
        );
    }

    @Test
    public void serverShouldBeStartedAndStopped()
            throws Exception {
        assertFalse(server.isRunning());
        server.start();
        try {
            assertTrue(server.isRunning());

            GpsServerResources resourcesAfterStart = snapshotResources(server);
            assertEquals(3, resourcesAfterStart.serverChannels().size());
            assertEquals(List.of(3, 4, 5), getPorts(resourcesAfterStart.serverChannels()));
            assertTrue(isAllActive(resourcesAfterStart.serverChannels()));
            assertEquals(1, countLoops(resourcesAfterStart.bossEventLoopGroup()));
            assertEquals(2, countLoops(resourcesAfterStart.workerEventLoopGroup()));

            try (Socket ignored = connect(resourcesAfterStart.serverChannels().get(0));
                 Socket ignored1 = connect(resourcesAfterStart.serverChannels().get(1));
                 Socket ignored2 = connect(resourcesAfterStart.serverChannels().get(2))) {
                verify(mockedMangoChannelInitializer, timeout(2000)).handlerAdded(any());
                verify(mockedCherryChannelInitializer, timeout(2000)).handlerAdded(any());
                verify(mockedLimeChannelInitializer, timeout(2000)).handlerAdded(any());
            }

            server.stop();

            assertFalse(server.isRunning());

            GpsServerResources resourcesAfterStop = snapshotResources(server);
            assertTrue(resourcesAfterStop.serverChannels().isEmpty());
            assertNull(resourcesAfterStop.bossEventLoopGroup());
            assertNull(resourcesAfterStop.workerEventLoopGroup());

            assertTrue(isAllClosed(resourcesAfterStart.serverChannels()));
            //noinspection resource
            assertTrue(resourcesAfterStart.bossEventLoopGroup().isTerminated());
            //noinspection resource
            assertTrue(resourcesAfterStart.workerEventLoopGroup().isTerminated());
        } finally {
            server.stop();
        }
    }

    @Test
    public void runningServerShouldNotBeStartedAgain() {
        server.start();
        try {
            GpsServerResources resourcesAfterFirstStart = snapshotResources(server);

            server.start();

            assertTrue(server.isRunning());

            GpsServerResources resourcesAfterSecondStart = snapshotResources(server);
            assertEquals(resourcesAfterFirstStart.serverChannels(), resourcesAfterSecondStart.serverChannels());
            assertTrue(isAllActive(resourcesAfterSecondStart.serverChannels()));
            assertSame(resourcesAfterFirstStart.bossEventLoopGroup(), resourcesAfterSecondStart.bossEventLoopGroup());
            assertSame(resourcesAfterFirstStart.workerEventLoopGroup(), resourcesAfterSecondStart.workerEventLoopGroup());
        } finally {
            server.stop();
        }
    }

    @Test
    public void serverShouldBeRestartedAfterStopping() {
        server.start();
        try {
            GpsServerResources resourcesAfterFirstStart = snapshotResources(server);

            server.stop();
            server.start();

            assertTrue(server.isRunning());

            GpsServerResources resourcesAfterSecondStart = snapshotResources(server);
            assertEquals(3, resourcesAfterSecondStart.serverChannels().size());
            assertEquals(List.of(3, 4, 5), getPorts(resourcesAfterSecondStart.serverChannels()));
            assertTrue(isAllActive(resourcesAfterSecondStart.serverChannels()));
            assertTrue(disjoint(resourcesAfterFirstStart.serverChannels(), resourcesAfterSecondStart.serverChannels()));
            assertNotSame(resourcesAfterFirstStart.bossEventLoopGroup(), resourcesAfterSecondStart.bossEventLoopGroup());
            assertNotSame(resourcesAfterFirstStart.workerEventLoopGroup(), resourcesAfterSecondStart.workerEventLoopGroup());
        } finally {
            server.stop();
        }
    }

    @Test
    public void serverShouldBeStoppedBeforeStarting() {
        server.stop();

        assertFalse(server.isRunning());

        GpsServerResources resourcesAfterStop = snapshotResources(server);
        assertTrue(resourcesAfterStop.serverChannels().isEmpty());
        assertNull(resourcesAfterStop.bossEventLoopGroup());
        assertNull(resourcesAfterStop.workerEventLoopGroup());
    }

    @Test
    public void serverResourcesShouldBeReleasedWhenPortIsOccupiedWhileStarting()
            throws Exception {
        try (ServerSocket ignored = new ServerSocket(5)) {
            GpsServer spiedServer = spy(server);
            AtomicReference<GpsServerResources> resourcesBeforeStopReference = new AtomicReference<>();
            doAnswer(
                    invocation -> {
                        resourcesBeforeStopReference.set(snapshotResources(spiedServer));
                        return invocation.callRealMethod();
                    }
            ).when(spiedServer).stop();

            try {
                var actual = assertThrows(ServerChannelCreationException.class, spiedServer::start);
                assertEquals("Failed to bind Lime server channel to port 5", actual.getMessage());
                assertInstanceOf(BindException.class, actual.getCause());
                verify(spiedServer).stop();

                GpsServerResources resourcesBeforeStop = resourcesBeforeStopReference.get();
                assertEquals(2, resourcesBeforeStop.serverChannels().size());
                assertTrue(isAllClosed(resourcesBeforeStop.serverChannels()));
                //noinspection resource
                assertTrue(resourcesBeforeStop.bossEventLoopGroup().isTerminated());
                //noinspection resource
                assertTrue(resourcesBeforeStop.workerEventLoopGroup().isTerminated());

                assertFalse(spiedServer.isRunning());

                GpsServerResources resourcesAfterStop = snapshotResources(spiedServer);
                assertTrue(resourcesAfterStop.serverChannels().isEmpty());
                assertNull(resourcesAfterStop.bossEventLoopGroup());
                assertNull(resourcesAfterStop.workerEventLoopGroup());
            } finally {
                spiedServer.stop();
            }
        }
    }

    @Test
    public void serverShouldNotBeStartedBecauseOfEmptyServerChannelConfigs() {
        GpsServer givenServer = new GpsServer(new GpsServerProperties(1, 2, null), List.of());

        IllegalStateException actual = assertThrows(IllegalStateException.class, givenServer::start);
        assertEquals("No protocol server channels configured", actual.getMessage());
        assertFalse(givenServer.isRunning());

        GpsServerResources resourcesAfterStart = snapshotResources(givenServer);
        assertTrue(resourcesAfterStart.serverChannels().isEmpty());
        assertNull(resourcesAfterStart.bossEventLoopGroup());
        assertNull(resourcesAfterStart.workerEventLoopGroup());
    }

    @SuppressWarnings({"unchecked", "DataFlowIssue"})
    private GpsServerResources snapshotResources(GpsServer server) {
        var serverChannels = (List<ServerChannel>) ReflectionTestUtils.getField(server, "serverChannels");
        var bossEventLoopGroup = (EventLoopGroup) ReflectionTestUtils.getField(server, "bossEventLoopGroup");
        var workerEventLoopGroup = (EventLoopGroup) ReflectionTestUtils.getField(server, "workerEventLoopGroup");
        return new GpsServerResources(List.copyOf(serverChannels), bossEventLoopGroup, workerEventLoopGroup);
    }

    private long countLoops(EventLoopGroup group) {
        return stream(group.spliterator(), false).count();
    }

    private List<Integer> getPorts(List<ServerChannel> serverChannels) {
        return serverChannels.stream()
                .map(channel -> (InetSocketAddress) channel.localAddress())
                .map(InetSocketAddress::getPort)
                .toList();
    }

    private boolean isAllActive(List<ServerChannel> serverChannels) {
        return serverChannels.stream().allMatch(Channel::isActive);
    }

    private Socket connect(ServerChannel serverChannel)
            throws Exception {
        Socket socket = new Socket();
        try {
            socket.connect(
                    new InetSocketAddress(
                            "127.0.0.1",
                            ((InetSocketAddress) serverChannel.localAddress()).getPort()
                    ),
                    2000
            );
            return socket;
        } catch (Exception exception) {
            socket.close();
            throw exception;
        }
    }

    private boolean isAllClosed(List<ServerChannel> serverChannels) {
        return serverChannels.stream().noneMatch(Channel::isOpen);
    }

    private record GpsServerResources(List<ServerChannel> serverChannels,
                                      EventLoopGroup bossEventLoopGroup,
                                      EventLoopGroup workerEventLoopGroup) {
    }
}
