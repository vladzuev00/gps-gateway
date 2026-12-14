package com.zuev.gpsgateway.service;

import com.zuev.gpsgateway.model.Message;
import com.zuev.gpsgateway.properties.KafkaProperties;
import com.zuev.gpsgateway.properties.KafkaProperties.Topics;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.TimeUnit;

import static java.util.Collections.emptyMap;
import static java.util.concurrent.TimeUnit.SECONDS;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public final class MessageServiceTest {

    @Mock
    private KafkaTemplate<Long, Message> mockedKafkaTemplate;

    @Mock
    private KafkaProperties mockedKafkaProperties;

    @Mock
    private ExecutorService mockedPublishExecutorService;

    private MessageService service;

    @BeforeEach
    public void initializeService() {
        service = new MessageService(mockedKafkaTemplate, mockedKafkaProperties, mockedPublishExecutorService);
    }

    @Test
    public void allMessagesShouldBePublishedAsync()
            throws Exception {
        List<Message> givenMessages = List.of(
                new Message(27.5, 53.9, 1000, null, null, null, null, null, emptyMap(), 255L),
                new Message(27.6, 54.0, 2000, null, null, null, null, null, emptyMap(), 256L)
        );

        stubExecuteAsyncTasksAsSync();

        when(mockedKafkaProperties.topics()).thenReturn(new Topics("test-messages"));

        CompletableFuture<SendResult<Long, Message>> givenFirstFuture = new CompletableFuture<>();
        when(mockedKafkaTemplate.send(eq("test-messages"), eq(255L), same(givenMessages.getFirst())))
                .thenReturn(givenFirstFuture);

        CompletableFuture<SendResult<Long, Message>> givenSecondFuture = new CompletableFuture<>();
        when(mockedKafkaTemplate.send(eq("test-messages"), eq(256L), same(givenMessages.get(1))))
                .thenReturn(givenSecondFuture);

        CompletableFuture<Void> actual = service.publishAllAsync(givenMessages);
        assertFalse(actual.isDone());
        givenFirstFuture.complete(null);
        assertFalse(actual.isDone());
        givenSecondFuture.complete(null);
        assertNull(actual.get(1, SECONDS));
    }

    private void stubExecuteAsyncTasksAsSync() {
        doAnswer(
                invocation -> {
                    invocation.getArgument(0, Runnable.class).run();
                    return null;
                }
        ).when(mockedPublishExecutorService).execute(any(Runnable.class));
    }
}
