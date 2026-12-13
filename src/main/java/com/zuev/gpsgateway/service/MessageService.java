package com.zuev.gpsgateway.service;

import com.zuev.gpsgateway.model.Message;
import com.zuev.gpsgateway.properties.KafkaProperties;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

import static java.util.concurrent.CompletableFuture.completedFuture;
import static java.util.concurrent.CompletableFuture.supplyAsync;

@Service
public final class MessageService {
    private final KafkaTemplate<Long, Message> kafkaTemplate;
    private final KafkaProperties kafkaProperties;
    private final Executor messagePublishExecutor;

    public MessageService(@Qualifier("messageKafkaTemplate") KafkaTemplate<Long, Message> kafkaTemplate,
                          KafkaProperties kafkaProperties,
                          @Qualifier("messagePublishExecutorService") Executor messagePublishExecutor) {
        this.kafkaTemplate = kafkaTemplate;
        this.kafkaProperties = kafkaProperties;
        this.messagePublishExecutor = messagePublishExecutor;
    }

    public CompletableFuture<Void> publishAllAsync(List<Message> messages) {
        if (messages.isEmpty()) {
            return completedFuture(null);
        }
        List<Message> messagesToPublish = List.copyOf(messages);
        return supplyAsync(
                () -> messagesToPublish.stream()
                        .map(message -> kafkaTemplate.send(kafkaProperties.topics().messages(), message.trackerId(), message))
                        .toArray(CompletableFuture<?>[]::new),
                messagePublishExecutor
        ).thenCompose(CompletableFuture::allOf);
    }
}
