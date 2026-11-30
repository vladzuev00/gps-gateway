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
    private ProtocolDecoder<?> mockedDecoder;

    @Mock
    private ProtocolEncoder mockedEncoder;

    @Mock
    private ProtocolHandler mockedHandler;

    @Mock
    private ExceptionHandler mockedExceptionHandler;

    @Captor
    private ArgumentCaptor<ReadTimeoutHandler> readTimeoutHandlerCaptor;

    private ProtocolChannelInitializer initializer;

    @BeforeEach
    public void initializeInitializer() {
        initializer = new TestProtocolChannelInitializer(
                GIVEN_READ_TIMEOUT,
                mockedDecoder,
                mockedEncoder,
                mockedHandler,
                mockedExceptionHandler
        );
    }

    @Test
    public void channelShouldBeInitialized() {
        SocketChannel givenChannel = mock(SocketChannel.class);

        ChannelPipeline givenPipeline = mock(ChannelPipeline.class);
        when(givenChannel.pipeline()).thenReturn(givenPipeline);
        when(givenPipeline.addLast(any(ReadTimeoutHandler.class))).thenReturn(givenPipeline);
        when(givenPipeline.addLast(same(mockedDecoder))).thenReturn(givenPipeline);
        when(givenPipeline.addLast(same(mockedEncoder))).thenReturn(givenPipeline);
        when(givenPipeline.addLast(same(mockedHandler))).thenReturn(givenPipeline);

        initializer.initChannel(givenChannel);

        InOrder inOrder = inOrder(givenPipeline);
        inOrder.verify(givenPipeline).addLast(readTimeoutHandlerCaptor.capture());
        inOrder.verify(givenPipeline).addLast(same(mockedDecoder));
        inOrder.verify(givenPipeline).addLast(same(mockedEncoder));
        inOrder.verify(givenPipeline).addLast(same(mockedHandler));
        inOrder.verify(givenPipeline).addLast(same(mockedExceptionHandler));
        inOrder.verifyNoMoreInteractions();

        long actualReadTimeoutMs = readTimeoutHandlerCaptor.getValue().getReaderIdleTimeInMillis();
        long expectedReadTimeoutMs = GIVEN_READ_TIMEOUT.toMillis();
        assertEquals(expectedReadTimeoutMs, actualReadTimeoutMs);
    }

    private static final class TestProtocolChannelInitializer extends ProtocolChannelInitializer {
        private final ProtocolDecoder<?> decoder;
        private final ProtocolEncoder encoder;
        private final ProtocolHandler handler;
        private final ExceptionHandler exceptionHandler;

        public TestProtocolChannelInitializer(Duration readTimeout,
                                              ProtocolDecoder<?> decoder,
                                              ProtocolEncoder encoder,
                                              ProtocolHandler handler,
                                              ExceptionHandler exceptionHandler) {
            super(readTimeout);
            this.decoder = decoder;
            this.encoder = encoder;
            this.handler = handler;
            this.exceptionHandler = exceptionHandler;
        }

        @Override
        protected ProtocolDecoder<?> createProtocolDecoder() {
            return decoder;
        }

        @Override
        protected ProtocolEncoder createProtocolEncoder() {
            return encoder;
        }

        @Override
        protected ProtocolHandler createProtocolHandler() {
            return handler;
        }

        @Override
        protected ExceptionHandler createExceptionHandler() {
            return exceptionHandler;
        }
    }
}
