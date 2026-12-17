package com.zuev.gpsgateway.service;

import com.zuev.gpsgateway.encoder.base.ProtocolEncoder;
import com.zuev.gpsgateway.encoder.lime.pkg.LimeSetDataIntervalCommandEncoder;
import com.zuev.gpsgateway.model.lime.LimeSetDataIntervalCommand;
import com.zuev.gpsgateway.registry.TrackerChannelRegistry;
import io.netty.buffer.ByteBuf;
import io.netty.channel.Channel;
import io.netty.channel.DefaultChannelPromise;
import io.netty.channel.embedded.EmbeddedChannel;
import io.netty.util.concurrent.ImmediateEventExecutor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public final class CommandServiceTest {

    @Mock
    private TrackerChannelRegistry mockedRegistry;

    @Mock
    private Channel mockedChannel;

    private CommandService service;

    @BeforeEach
    public void initializeService() {
        service = new CommandService(mockedRegistry);
    }

    @Test
    public void commandShouldBeSentAsync() {
        LimeSetDataIntervalCommand givenCommand = new LimeSetDataIntervalCommand(60);
        DefaultChannelPromise givenWriteFuture = stubWrite(givenCommand);

        CompletableFuture<Void> actual = service.sendAsync(1L, givenCommand);

        assertFalse(actual.isDone());
        givenWriteFuture.setSuccess();
        assertNull(actual.join());
        verify(mockedChannel).writeAndFlush(same(givenCommand));
        verifyNoMoreInteractions(mockedChannel);
    }

    @Test
    public void commandShouldBeIgnoredWhenTrackerChannelIsMissing() {
        when(mockedRegistry.findChannel(1L)).thenReturn(Optional.empty());

        CompletableFuture<Void> actual = service.sendAsync(1L, new LimeSetDataIntervalCommand(60));

        assertTrue(actual.isDone());
        assertNull(actual.join());
        verifyNoInteractions(mockedChannel);
    }

    @Test
    public void commandShouldFailWhenWriteFails() {
        LimeSetDataIntervalCommand givenCommand = new LimeSetDataIntervalCommand(60);
        DefaultChannelPromise givenWriteFuture = stubWrite(givenCommand);
        RuntimeException givenException = new RuntimeException("Connection closed");

        CompletableFuture<Void> actual = service.sendAsync(1L, givenCommand);
        givenWriteFuture.setFailure(givenException);

        CompletionException actualException = assertThrows(CompletionException.class, actual::join);
        assertSame(givenException, actualException.getCause());
    }

    @Test
    public void commandShouldFailWhenWriteThrowsException() {
        LimeSetDataIntervalCommand givenCommand = new LimeSetDataIntervalCommand(60);
        RuntimeException givenException = new RuntimeException("Write rejected");
        when(mockedRegistry.findChannel(1L)).thenReturn(Optional.of(mockedChannel));
        when(mockedChannel.writeAndFlush(givenCommand)).thenThrow(givenException);

        CompletableFuture<Void> actual = service.sendAsync(1L, givenCommand);

        CompletionException actualException = assertThrows(CompletionException.class, actual::join);
        assertSame(givenException, actualException.getCause());
    }

    @Test
    public void commandShouldBeCancelledWhenWriteIsCancelled() {
        LimeSetDataIntervalCommand givenCommand = new LimeSetDataIntervalCommand(60);
        DefaultChannelPromise givenWriteFuture = stubWrite(givenCommand);

        CompletableFuture<Void> actual = service.sendAsync(1L, givenCommand);
        givenWriteFuture.cancel(false);

        assertTrue(actual.isCancelled());
    }

    @Test
    public void commandShouldBeSentOnlyByGatewayWithTrackerChannel() {
        TrackerChannelRegistry firstRegistry = new TrackerChannelRegistry();
        TrackerChannelRegistry secondRegistry = new TrackerChannelRegistry();
        CommandService firstGateway = new CommandService(firstRegistry);
        CommandService secondGateway = new CommandService(secondRegistry);
        EmbeddedChannel givenChannel = new EmbeddedChannel(
                new ProtocolEncoder(List.of(new LimeSetDataIntervalCommandEncoder()))
        );
        try {
            secondRegistry.register(1L, givenChannel);
            LimeSetDataIntervalCommand givenCommand = new LimeSetDataIntervalCommand(60);

            CompletableFuture.allOf(
                    firstGateway.sendAsync(1L, givenCommand),
                    secondGateway.sendAsync(1L, givenCommand)
            ).join();

            ByteBuf actual = givenChannel.readOutbound();
            assertNotNull(actual);
            try {
                byte[] actualBytes = new byte[actual.readableBytes()];
                actual.readBytes(actualBytes);
                assertArrayEquals(new byte[]{0x03, 0x00, 0x0C, 0x3C, 0x00}, actualBytes);
            } finally {
                actual.release();
            }
            assertNull(givenChannel.readOutbound());
        } finally {
            givenChannel.finishAndReleaseAll();
        }
    }

    private DefaultChannelPromise stubWrite(LimeSetDataIntervalCommand command) {
        DefaultChannelPromise writeFuture = new DefaultChannelPromise(mockedChannel, ImmediateEventExecutor.INSTANCE);
        when(mockedRegistry.findChannel(1L)).thenReturn(Optional.of(mockedChannel));
        when(mockedChannel.writeAndFlush(command)).thenReturn(writeFuture);
        return writeFuture;
    }
}
