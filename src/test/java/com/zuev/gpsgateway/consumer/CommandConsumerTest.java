package com.zuev.gpsgateway.consumer;

import com.zuev.gpsgateway.model.lime.LimeSetDataIntervalCommand;
import com.zuev.gpsgateway.service.CommandService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public final class CommandConsumerTest {

    @Mock
    private CommandService mockedService;

    private CommandConsumer consumer;

    @BeforeEach
    public void initializeConsumer() {
        consumer = new CommandConsumer(mockedService);
    }

    @ParameterizedTest
    @ValueSource(ints = {1, 60, 65_535})
    public void commandShouldBeConsumed(int givenSeconds) {
        LimeSetDataIntervalCommand givenCommand = new LimeSetDataIntervalCommand(givenSeconds);
        CompletableFuture<Void> givenFuture = new CompletableFuture<>();
        when(mockedService.sendAsync(1L, givenCommand)).thenReturn(givenFuture);

        CompletableFuture<Void> actual = consumer.consume(givenCommand, 1L);

        assertSame(givenFuture, actual);
        assertFalse(actual.isDone());
        verify(mockedService).sendAsync(1L, givenCommand);
    }

    @ParameterizedTest
    @ValueSource(ints = {-1, 0, 65_536})
    public void invalidIntervalShouldBeRejected(int givenSeconds) {
        CompletableFuture<Void> actual = consumer.consume(new LimeSetDataIntervalCommand(givenSeconds), 1L);

        CompletionException exception = assertThrows(CompletionException.class, actual::join);
        assertInstanceOf(IllegalArgumentException.class, exception.getCause());
        verifyNoInteractions(mockedService);
    }

    @Test
    public void synchronousFailureShouldBeReturnedAsFailedFuture() {
        LimeSetDataIntervalCommand givenCommand = new LimeSetDataIntervalCommand(60);
        RuntimeException givenException = new RuntimeException("Send rejected");
        when(mockedService.sendAsync(1L, givenCommand)).thenThrow(givenException);

        CompletableFuture<Void> actual = consumer.consume(givenCommand, 1L);

        CompletionException exception = assertThrows(CompletionException.class, actual::join);
        assertSame(givenException, exception.getCause());
    }
}
