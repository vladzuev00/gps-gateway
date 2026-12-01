package com.zuev.gpsgateway.server;

import com.zuev.gpsgateway.channelinitializer.cherry.CherryProtocolChannelInitializer;
import com.zuev.gpsgateway.channelinitializer.lime.LimeProtocolChannelInitializer;
import com.zuev.gpsgateway.channelinitializer.mango.MangoProtocolChannelInitializer;
import com.zuev.gpsgateway.config.GpsServerProperties;
import com.zuev.gpsgateway.config.GpsServerProperties.ProtocolProperties;
import com.zuev.gpsgateway.config.GpsServerProperties.ProtocolsProperties;
import io.netty.channel.EventLoopGroup;
import io.netty.channel.ServerChannel;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.net.BindException;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.StreamSupport;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.util.ReflectionTestUtils.getField;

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
                mockedMangoChannelInitializer,
                mockedCherryChannelInitializer,
                mockedLimeChannelInitializer
        );
    }

    //TODO refactor
    @Test
    public void serverShouldBeStartedAndStopped() throws Exception {
        assertFalse(server.isRunning());
        server.start();
        try {
            assertTrue(server.isRunning());

            ServerResources actual = getResources();
            assertEquals(3, actual.channels().size());
            assertEquals(1, StreamSupport.stream(actual.boss().spliterator(), false).count());
            assertEquals(2, StreamSupport.stream(actual.worker().spliterator(), false).count());
            assertEquals(3, actual.channels().stream().map(ServerChannel::localAddress).distinct().count());
            for (ServerChannel channel : actual.channels()) {
                assertTrue(channel.isActive());
            }

            try (Socket mangoConnection = connect(actual.channels().get(0));
                 Socket cherryConnection = connect(actual.channels().get(1));
                 Socket limeConnection = connect(actual.channels().get(2))) {
                verify(mockedMangoChannelInitializer, timeout(2_000)).handlerAdded(any());
                verify(mockedCherryChannelInitializer, timeout(2_000)).handlerAdded(any());
                verify(mockedLimeChannelInitializer, timeout(2_000)).handlerAdded(any());

                server.stop();

                assertStopped(actual);
            }
        } finally {
            server.stop();
        }
    }

//    //TODO refactor
//    @Test
//    public void runningServerShouldNotBeStartedAgain() {
//        try {
//            server.start();
//            ServerResources expectedResources = getResources();
//
//            server.start();
//
//            assertTrue(server.isRunning());
//            ServerResources actualResources = getResources();
//            assertSame(expectedResources.boss(), actualResources.boss());
//            assertSame(expectedResources.worker(), actualResources.worker());
//            assertEquals(expectedResources.channels(), actualResources.channels());
//        } finally {
//            server.stop();
//        }
//    }
//
//    //TODO refactor
//    @Test
//    public void serverShouldBeRestartedAfterStopping() {
//        try {
//            server.start();
//            ServerResources previousResources = getResources();
//            server.stop();
//            assertStopped(previousResources);
//
//            server.start();
//
//            assertTrue(server.isRunning());
//            ServerResources actualResources = getResources();
//            assertNotSame(previousResources.boss(), actualResources.boss());
//            assertNotSame(previousResources.worker(), actualResources.worker());
//            assertEquals(3, actualResources.channels().size());
//            for (ServerChannel channel : actualResources.channels()) {
//                assertTrue(channel.isActive());
//                assertFalse(previousResources.channels().contains(channel));
//            }
//        } finally {
//            server.stop();
//        }
//    }
//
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
//                assertEquals(givenProtocolIndex, resources.channels().size());
//                assertStopped(resources);
//            } finally {
//                server.stop();
//            }
//        }
//    }

    //TODO refactor
    private GpsServer createServer(int mangoPort, int cherryPort, int limePort) {
        return new GpsServer(
                new GpsServerProperties(
                        1,
                        2,
                        new ProtocolsProperties(
                                new ProtocolProperties(mangoPort, null),
                                new ProtocolProperties(cherryPort, null),
                                new ProtocolProperties(limePort, null)
                        )
                ),
                mockedMangoChannelInitializer,
                mockedCherryChannelInitializer,
                mockedLimeChannelInitializer
        );
    }

    //TODO refactor
    private Socket connect(ServerChannel channel) throws Exception {
        InetSocketAddress address = (InetSocketAddress) channel.localAddress();
        Socket socket = new Socket();
        try {
            socket.connect(new InetSocketAddress("127.0.0.1", address.getPort()), 2_000);
            return socket;
        } catch (Exception exception) {
            socket.close();
            throw exception;
        }
    }

    //TODO refactor
    private ServerResources getResources(GpsServer server) {
        return new ServerResources(
                (EventLoopGroup) getField(server, "bossEventLoopGroup"),
                (EventLoopGroup) getField(server, "workerEventLoopGroup"),
                List.copyOf(getServerChannels())
        );
    }

    //TODO refactor
    @SuppressWarnings("unchecked")
    private List<ServerChannel> getServerChannels() {
        return (List<ServerChannel>) getField(server, "serverChannels");
    }

    //TODO refactor
    private void assertStopped(ServerResources resources) {
        assertFalse(server.isRunning());
        assertTrue(getServerChannels().isEmpty());
        assertNull(getField(server, "bossEventLoopGroup"));
        assertNull(getField(server, "workerEventLoopGroup"));
        assertTrue(resources.boss().isTerminated());
        assertTrue(resources.worker().isTerminated());
        for (ServerChannel channel : resources.channels()) {
            assertFalse(channel.isOpen());
        }
    }

    //TODO refactor
    private record ServerResources(EventLoopGroup boss, EventLoopGroup worker, List<ServerChannel> channels) {
    }
}
