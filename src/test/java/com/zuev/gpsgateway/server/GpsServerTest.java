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

            GpsServerResources resourceSnapshotWhileRun = snapshotResources(server);
            assertEquals(3, resourceSnapshotWhileRun.serverChannels().size());
            assertEquals(List.of(3, 4, 5), getPorts(resourceSnapshotWhileRun.serverChannels()));
            assertTrue(isAllActive(resourceSnapshotWhileRun.serverChannels()));
            assertEquals(1, countLoops(resourceSnapshotWhileRun.bossEventLoopGroup()));
            assertEquals(2, countLoops(resourceSnapshotWhileRun.workerEventLoopGroup()));

            try (Socket ignored = connect(resourceSnapshotWhileRun.serverChannels().get(0));
                 Socket ignored1 = connect(resourceSnapshotWhileRun.serverChannels().get(1));
                 Socket ignored2 = connect(resourceSnapshotWhileRun.serverChannels().get(2))) {
                verify(mockedMangoChannelInitializer, timeout(2_000)).handlerAdded(any());
                verify(mockedCherryChannelInitializer, timeout(2_000)).handlerAdded(any());
                verify(mockedLimeChannelInitializer, timeout(2_000)).handlerAdded(any());
            }

            server.stop();

            GpsServerResources resourcesSnapshotWhileStop = snapshotResources(server);
            assertFalse(server.isRunning());
            assertTrue(resourcesSnapshotWhileStop.serverChannels().isEmpty());
            assertNull(resourcesSnapshotWhileStop.bossEventLoopGroup());
            assertNull(resourcesSnapshotWhileStop.workerEventLoopGroup());
            assertTrue(isAllClosed(resourceSnapshotWhileRun.serverChannels()));
            //noinspection resource
            assertTrue(resourceSnapshotWhileRun.bossEventLoopGroup().isTerminated());
            //noinspection resource
            assertTrue(resourceSnapshotWhileRun.workerEventLoopGroup().isTerminated());
        } finally {
            server.stop();
        }
    }

    @Test
    public void runningServerShouldNotBeStartedAgain() {
        server.start();
        try {
            GpsServerResources resourcesSnapshotAfterFirstStart = snapshotResources(server);

            server.start();

            assertTrue(server.isRunning());
            GpsServerResources resourcesSnapshotAfterSecondStart = snapshotResources(server);
            assertEquals(resourcesSnapshotAfterFirstStart.serverChannels(), resourcesSnapshotAfterSecondStart.serverChannels());
            assertTrue(isAllActive(resourcesSnapshotAfterSecondStart.serverChannels()));
            assertSame(resourcesSnapshotAfterFirstStart.bossEventLoopGroup(), resourcesSnapshotAfterSecondStart.bossEventLoopGroup());
            assertSame(resourcesSnapshotAfterFirstStart.workerEventLoopGroup(), resourcesSnapshotAfterSecondStart.workerEventLoopGroup());
        } finally {
            server.stop();
        }
    }

    //TODO refactor
    @Test
    public void serverShouldBeRestartedAfterStopping() {
        try {
            server.start();
            GpsServerResources resourcesAfterFirstStart = snapshotResources(server);
            server.stop();

            GpsServerResources resourcesAfterStop = snapshotResources(server);
            assertFalse(server.isRunning());
            assertTrue(resourcesAfterStop.serverChannels().isEmpty());
            assertNull(resourcesAfterStop.bossEventLoopGroup());
            assertNull(resourcesAfterStop.workerEventLoopGroup());
            //noinspection resource
            assertTrue(resourcesAfterFirstStart.bossEventLoopGroup().isTerminated());
            //noinspection resource
            assertTrue(resourcesAfterFirstStart.workerEventLoopGroup().isTerminated());
            assertTrue(isAllClosed(resourcesAfterFirstStart.serverChannels()));

            server.start();

            assertTrue(server.isRunning());
            GpsServerResources resourcesAfterSecondStart = snapshotResources(server);
            assertNotSame(resourcesAfterFirstStart.bossEventLoopGroup(), resourcesAfterSecondStart.bossEventLoopGroup());
            assertNotSame(resourcesAfterFirstStart.workerEventLoopGroup(), resourcesAfterSecondStart.workerEventLoopGroup());
            assertEquals(3, resourcesAfterSecondStart.serverChannels().size());
            assertEquals(1, countLoops(resourcesAfterSecondStart.bossEventLoopGroup()));
            assertEquals(2, countLoops(resourcesAfterSecondStart.workerEventLoopGroup()));
            assertEquals(List.of(3, 4, 5), getPorts(resourcesAfterSecondStart.serverChannels()));
            assertTrue(isAllActive(resourcesAfterSecondStart.serverChannels()));
            for (ServerChannel channel : resourcesAfterSecondStart.serverChannels()) {
                assertFalse(resourcesAfterFirstStart.serverChannels().contains(channel));
            }
        } finally {
            server.stop();
        }
    }

//    //TODO refactor
//    @Test
//    public void serverShouldBeStoppedBeforeStarting() {
//        assertDoesNotThrow(() -> server.stop());
//
//        assertFalse(server.isRunning());
//        assertTrue(getServerChannels().isEmpty());
//        assertNull(getField(server, "bossEventLoopGroup"));
//        assertNull(getField(server, "workerEventLoopGroup"));
//    }
//
//    //TODO refactor
//    @ParameterizedTest
//    @ValueSource(ints = {0, 1, 2})
//    public void serverShouldReleaseResourcesWhenPortIsOccupied(int givenProtocolIndex) throws Exception {
//        try (ServerSocket givenOccupiedSocket = new ServerSocket(0)) {
//            int[] givenPorts = {0, 0, 0};
//            givenPorts[givenProtocolIndex] = givenOccupiedSocket.getLocalPort();
//            server = spy(createServer(givenPorts[0], givenPorts[1], givenPorts[2]));
//            List<ServerResources> resourcesBeforeStop = new ArrayList<>();
//            doAnswer(invocation -> {
//                resourcesBeforeStop.add(getResources());
//                return invocation.callRealMethod();
//            }).when(server).stop();
//
//            try {
//                IllegalStateException actual = assertThrows(IllegalStateException.class, server::start);
//
//                String protocolName = List.of("Mango", "Cherry", "Lime").get(givenProtocolIndex);
//                assertEquals(
//                        "Failed to bind %s server channel to port %d"
//                                .formatted(protocolName, givenOccupiedSocket.getLocalPort()),
//                        actual.getMessage()
//                );
//                assertInstanceOf(BindException.class, actual.getCause());
//                assertEquals(1, resourcesBeforeStop.size());
//                ServerResources resources = resourcesBeforeStop.getFirst();
//                assertEquals(givenProtocolIndex, resources.serverChannels().size());
//                assertStopped(resources);
//            } finally {
//                server.stop();
//            }
//        }
//    }

    //TODO refactor
    @Test
    public void serverShouldBeStoppedBeforeStarting() {
        server.stop();

        GpsServerResources resources = snapshotResources(server);
        assertFalse(server.isRunning());
        assertTrue(resources.serverChannels().isEmpty());
        assertNull(resources.bossEventLoopGroup());
        assertNull(resources.workerEventLoopGroup());
    }

    @Test
    public void serverShouldRejectEmptyChannelConfigList() {
        server = new GpsServer(new GpsServerProperties(1, 2, null), List.of());

        IllegalStateException failure = assertThrows(IllegalStateException.class, server::start);

        assertEquals("No protocol server channels configured", failure.getMessage());
        assertFalse(server.isRunning());
        GpsServerResources resources = snapshotResources(server);
        assertTrue(resources.serverChannels().isEmpty());
        assertNull(resources.bossEventLoopGroup());
        assertNull(resources.workerEventLoopGroup());
    }

    @Test
    public void serverShouldReleaseBoundPortsWhenAnotherPortIsOccupied() throws Exception {
        try (ServerSocket availablePort = new ServerSocket(0);
             ServerSocket occupiedPort = new ServerSocket(0)) {
            int firstPort = availablePort.getLocalPort();
            int secondPort = occupiedPort.getLocalPort();
            availablePort.close();
            server = new GpsServer(
                    new GpsServerProperties(1, 2, null),
                    List.of(
                            new ProtocolServerChannelConfig("Mango", firstPort, mockedMangoChannelInitializer),
                            new ProtocolServerChannelConfig("Cherry", secondPort, mockedCherryChannelInitializer)
                    )
            );

            ServerChannelCreationException failure = assertThrows(ServerChannelCreationException.class, server::start);

            assertInstanceOf(BindException.class, failure.getCause());
            assertFalse(server.isRunning());
            GpsServerResources resources = snapshotResources(server);
            assertTrue(resources.serverChannels().isEmpty());
            assertNull(resources.bossEventLoopGroup());
            assertNull(resources.workerEventLoopGroup());
            try (ServerSocket rebound = new ServerSocket(firstPort)) {
                assertTrue(rebound.isBound());
            }
        } finally {
            server.stop();
        }
    }

    //TODO refactor
    @SuppressWarnings("unchecked")
    private GpsServerResources snapshotResources(GpsServer server) {
        List<ServerChannel> serverChannels = (List<ServerChannel>) ReflectionTestUtils.getField(server, "serverChannels");
        return new GpsServerResources(
                List.copyOf(serverChannels),
                (EventLoopGroup) ReflectionTestUtils.getField(server, "bossEventLoopGroup"),
                (EventLoopGroup) ReflectionTestUtils.getField(server, "workerEventLoopGroup")
        );
    }

    //TODO refactor
    private long countLoops(EventLoopGroup group) {
        return stream(group.spliterator(), false).count();
    }

    //TODO refactor
    private List<Integer> getPorts(List<ServerChannel> serverChannels) {
        return serverChannels.stream()
                .map(channel -> (InetSocketAddress) channel.localAddress())
                .map(InetSocketAddress::getPort)
                .toList();
    }

    //TODO refactor
    private boolean isAllActive(List<ServerChannel> serverChannels) {
        return serverChannels.stream().allMatch(Channel::isActive);
    }

    //TODO refactor
    private Socket connect(ServerChannel serverChannel)
            throws Exception {
        Socket socket = new Socket();
        try {
            socket.connect(new InetSocketAddress("127.0.0.1", ((InetSocketAddress) serverChannel.localAddress()).getPort()), 2_000);
            return socket;
        } catch (Exception exception) {
            socket.close();
            throw exception;
        }
    }

    //TODO refactor
    private boolean isAllClosed(List<ServerChannel> serverChannels) {
        return serverChannels.stream().noneMatch(Channel::isOpen);
    }

//    //TODO refactor
//    private ServerResources getResources(GpsServer server) {
//        return new ServerResources(
//                (EventLoopGroup) getField(server, "bossEventLoopGroup"),
//                (EventLoopGroup) getField(server, "workerEventLoopGroup"),
//                List.copyOf(getServerChannels())
//        );
//    }
//
//    //TODO refactor
//    @SuppressWarnings("unchecked")
//    private List<ServerChannel> getServerChannels() {
//        return (List<ServerChannel>) getField(server, "serverChannels");
//    }
//
//    //TODO refactor
//    private void assertStopped(ServerResources resources) {
//        assertFalse(server.isRunning());
//        assertTrue(getServerChannels().isEmpty());
//        assertNull(getField(server, "bossEventLoopGroup"));
//        assertNull(getField(server, "workerEventLoopGroup"));
//        assertTrue(resources.bossEventLoopGroup().isTerminated());
//        assertTrue(resources.workerEventLoopGroup().isTerminated());
//        for (ServerChannel channel : resources.serverChannels()) {
//            assertFalse(channel.isOpen());
//        }
//    }

    //TODO refactor
    private record GpsServerResources(List<ServerChannel> serverChannels,
                                      EventLoopGroup bossEventLoopGroup,
                                      EventLoopGroup workerEventLoopGroup) {
    }
}
