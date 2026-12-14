package com.zuev.gpsgateway.service;

import com.zuev.gpsgateway.model.Message;
import com.zuev.gpsgateway.properties.KafkaProperties;
import com.zuev.gpsgateway.properties.KafkaProperties.Topics;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;

import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.ExecutorService;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public final class MessageServiceTest {
    private static final String GIVEN_TOPIC = "test-messages";

    @Mock
    private KafkaTemplate<Long, Message> mockedKafkaTemplate;

    @Mock
    private KafkaProperties mockedKafkaProperties;

    @Mock
    private ExecutorService mockedExecutorService;

    private MessageService service;

    @BeforeEach
    public void initializeService() {
        service = new MessageService(mockedKafkaTemplate, mockedKafkaProperties, mockedExecutorService);
    }

    @Test
    public void messagesShouldBePublished() {
        runSubmittedTasksInline();
        when(mockedKafkaProperties.topics()).thenReturn(new Topics(GIVEN_TOPIC));
        Message givenFirstMessage = new Message(27.5, 53.9, 1000, null, null, null, null, null, Map.of(), 1L);
        Message givenSecondMessage = new Message(27.6, 54.0, 2000, null, null, null, null, null, Map.of(), 2L);
        CompletableFuture<SendResult<Long, Message>> givenFirstFuture = new CompletableFuture<>();
        CompletableFuture<SendResult<Long, Message>> givenSecondFuture = new CompletableFuture<>();
        when(mockedKafkaTemplate.send(GIVEN_TOPIC, 1L, givenFirstMessage)).thenReturn(givenFirstFuture);
        when(mockedKafkaTemplate.send(GIVEN_TOPIC, 2L, givenSecondMessage)).thenReturn(givenSecondFuture);

        CompletableFuture<Void> actual = service.publishAllAsync(List.of(givenFirstMessage, givenSecondMessage));

        assertFalse(actual.isDone());
        givenSecondFuture.complete(null);
        assertFalse(actual.isDone());
        givenFirstFuture.complete(null);
        assertNull(actual.join());
        verify(mockedKafkaTemplate).send(GIVEN_TOPIC, 1L, givenFirstMessage);
        verify(mockedKafkaTemplate).send(GIVEN_TOPIC, 2L, givenSecondMessage);
        verifyNoMoreInteractions(mockedKafkaTemplate);
    }

    @Test
    public void publicationShouldFailWhenSendFutureFails() {
        runSubmittedTasksInline();
        when(mockedKafkaProperties.topics()).thenReturn(new Topics(GIVEN_TOPIC));
        Message givenMessage = new Message(27.5, 53.9, 1000, null, null, null, null, null, Map.of(), 1L);
        CompletableFuture<SendResult<Long, Message>> givenSendFuture = new CompletableFuture<>();
        RuntimeException givenException = new RuntimeException("Kafka unavailable");
        when(mockedKafkaTemplate.send(GIVEN_TOPIC, 1L, givenMessage)).thenReturn(givenSendFuture);

        CompletableFuture<Void> actual = service.publishAllAsync(List.of(givenMessage));
        givenSendFuture.completeExceptionally(givenException);

        CompletionException actualException = assertThrows(CompletionException.class, actual::join);
        assertSame(givenException, actualException.getCause());
    }

    @Test
    public void publicationShouldFailWhenSendThrowsException() {
        runSubmittedTasksInline();
        when(mockedKafkaProperties.topics()).thenReturn(new Topics(GIVEN_TOPIC));
        Message givenMessage = new Message(27.5, 53.9, 1000, null, null, null, null, null, Map.of(), 1L);
        RuntimeException givenException = new RuntimeException("Serialization failed");
        when(mockedKafkaTemplate.send(GIVEN_TOPIC, 1L, givenMessage)).thenThrow(givenException);

        CompletableFuture<Void> actual = service.publishAllAsync(List.of(givenMessage));

        CompletionException actualException = assertThrows(CompletionException.class, actual::join);
        assertSame(givenException, actualException.getCause());
    }

    @Test
    public void emptyMessagesShouldNotBePublished() {
        CompletableFuture<Void> actual = service.publishAllAsync(List.of());

        assertNull(actual.join());
        verifyNoInteractions(mockedKafkaTemplate, mockedExecutorService);
    }

    @Test
    public void messagesShouldBePublishedUsingExecutor() {
        when(mockedKafkaProperties.topics()).thenReturn(new Topics(GIVEN_TOPIC));
        Message givenMessage = new Message(27.5, 53.9, 1000, null, null, null, null, null, Map.of(), 1L);
        when(mockedKafkaTemplate.send(GIVEN_TOPIC, 1L, givenMessage)).thenReturn(CompletableFuture.completedFuture(null));

        CompletableFuture<Void> actual = service.publishAllAsync(List.of(givenMessage));

        assertFalse(actual.isDone());
        verifyNoInteractions(mockedKafkaTemplate);
        ArgumentCaptor<Runnable> taskCaptor = ArgumentCaptor.forClass(Runnable.class);
        verify(mockedExecutorService).execute(taskCaptor.capture());
        taskCaptor.getValue().run();
        assertNull(actual.join());
        verify(mockedKafkaTemplate).send(GIVEN_TOPIC, 1L, givenMessage);
    }

    private void runSubmittedTasksInline() {
        doAnswer(invocation -> {
            invocation.getArgument(0, Runnable.class).run();
            return null;
        }).when(mockedExecutorService).execute(any(Runnable.class));
    }
}
