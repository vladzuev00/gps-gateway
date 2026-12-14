package com.zuev.gpsgateway.service;

import com.zuev.gpsgateway.model.Message;
import com.zuev.gpsgateway.properties.KafkaProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;

import static java.util.concurrent.CompletableFuture.completedFuture;
import static java.util.concurrent.CompletableFuture.supplyAsync;

@Service
@RequiredArgsConstructor
public final class MessageService {

    @Qualifier("messageKafkaTemplate")
    private final KafkaTemplate<Long, Message> kafkaTemplate;

    private final KafkaProperties kafkaProperties;

    @Qualifier("messagePublishExecutorService")
    private final ExecutorService publishExecutorService;

    public CompletableFuture<Void> publishAllAsync(List<Message> messages) {
        if (messages.isEmpty()) {
            return completedFuture(null);
        }
        return supplyAsync(
                () -> messages.stream()
                        .map(this::publishAsync)
                        .toArray(CompletableFuture<?>[]::new),
                publishExecutorService
        ).thenCompose(CompletableFuture::allOf);
    }

    private CompletableFuture<?> publishAsync(Message message) {
        return kafkaTemplate.send(kafkaProperties.topics().messages(), message.trackerId(), message);
    }
}
