package com.zuev.gpsgateway.channelinitializer.base;

import com.zuev.gpsgateway.decoder.base.ProtocolDecoder;
import com.zuev.gpsgateway.encoder.base.ProtocolEncoder;
import com.zuev.gpsgateway.exceptionhandler.base.ExceptionHandler;
import com.zuev.gpsgateway.handler.base.ProtocolHandler;
import io.netty.channel.ChannelPipeline;
import io.netty.channel.socket.SocketChannel;
import io.netty.handler.timeout.ReadTimeoutHandler;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public final class ProtocolChannelInitializerTest {
    private static final Duration GIVEN_READ_TIMEOUT = Duration.ofMillis(1_500);

    @Mock
    private ProtocolDecoder<?> mockedProtocolDecoder;

    @Mock
    private ProtocolEncoder mockedProtocolEncoder;

    @Mock
    private ProtocolHandler mockedProtocolHandler;

    @Mock
    private ExceptionHandler mockedExceptionHandler;

    @Captor
    private ArgumentCaptor<ReadTimeoutHandler> readTimeoutHandlerCaptor;

    private ProtocolChannelInitializer initializer;

    @BeforeEach
    public void initializeInitializer() {
        initializer = new TestProtocolChannelInitializer(
                GIVEN_READ_TIMEOUT,
                mockedProtocolDecoder,
                mockedProtocolEncoder,
                mockedProtocolHandler,
                mockedExceptionHandler
        );
    }

    @Test
    public void channelShouldBeInitialized() {
        SocketChannel givenChannel = mock(SocketChannel.class);

        ChannelPipeline givenPipeline = mock(ChannelPipeline.class);
        when(givenChannel.pipeline()).thenReturn(givenPipeline);
        when(givenPipeline.addLast(any(ReadTimeoutHandler.class))).thenReturn(givenPipeline);
        when(givenPipeline.addLast(same(mockedProtocolDecoder))).thenReturn(givenPipeline);
        when(givenPipeline.addLast(same(mockedProtocolEncoder))).thenReturn(givenPipeline);
        when(givenPipeline.addLast(same(mockedProtocolHandler))).thenReturn(givenPipeline);

        initializer.initChannel(givenChannel);

        InOrder inOrder = inOrder(givenPipeline);
        inOrder.verify(givenPipeline).addLast(readTimeoutHandlerCaptor.capture());
        inOrder.verify(givenPipeline).addLast(same(mockedProtocolDecoder));
        inOrder.verify(givenPipeline).addLast(same(mockedProtocolEncoder));
        inOrder.verify(givenPipeline).addLast(same(mockedProtocolHandler));
        inOrder.verify(givenPipeline).addLast(same(mockedExceptionHandler));
        inOrder.verifyNoMoreInteractions();

        long actualReadTimeoutMs = readTimeoutHandlerCaptor.getValue().getReaderIdleTimeInMillis();
        long expectedReadTimeoutMs = GIVEN_READ_TIMEOUT.toMillis();
        assertEquals(expectedReadTimeoutMs, actualReadTimeoutMs);
    }

    private static final class TestProtocolChannelInitializer extends ProtocolChannelInitializer {
        private final ProtocolDecoder<?> protocolDecoder;
        private final ProtocolEncoder protocolEncoder;
        private final ProtocolHandler protocolHandler;
        private final ExceptionHandler exceptionHandler;

        public TestProtocolChannelInitializer(Duration readTimeout,
                                              ProtocolDecoder<?> protocolDecoder,
                                              ProtocolEncoder protocolEncoder,
                                              ProtocolHandler protocolHandler,
                                              ExceptionHandler exceptionHandler) {
            super(readTimeout);
            this.protocolDecoder = protocolDecoder;
            this.protocolEncoder = protocolEncoder;
            this.protocolHandler = protocolHandler;
            this.exceptionHandler = exceptionHandler;
        }

        @Override
        protected ProtocolDecoder<?> createProtocolDecoder() {
            return protocolDecoder;
        }

        @Override
        protected ProtocolEncoder createProtocolEncoder() {
            return protocolEncoder;
        }

        @Override
        protected ProtocolHandler createProtocolHandler() {
            return protocolHandler;
        }

        @Override
        protected ExceptionHandler createExceptionHandler() {
            return exceptionHandler;
        }
    }
}
