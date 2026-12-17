package com.zuev.gpsgateway.consumer;

import com.zuev.gpsgateway.model.lime.LimeSetDataIntervalCommand;
import com.zuev.gpsgateway.service.CommandService;
import lombok.RequiredArgsConstructor;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

import java.util.concurrent.CompletableFuture;

import static java.util.concurrent.CompletableFuture.failedFuture;

@Component
@RequiredArgsConstructor
public final class CommandConsumer {
    private static final int MIN_INTERVAL_SECONDS = 1;
    private static final int MAX_INTERVAL_SECONDS = 65_535;

    private final CommandService commandService;

    @KafkaListener(
            id = "commandConsumer",
            idIsGroup = false,
            topics = "${kafka.topics.commands}",
            containerFactory = "commandKafkaListenerContainerFactory"
    )
    public CompletableFuture<Void> consume(@Payload LimeSetDataIntervalCommand command,
                                          @Header(KafkaHeaders.RECEIVED_KEY) long trackerId) {
        try {
            if (command.seconds() < MIN_INTERVAL_SECONDS || command.seconds() > MAX_INTERVAL_SECONDS) {
                throw new IllegalArgumentException("Interval must be between " + MIN_INTERVAL_SECONDS
                        + " and " + MAX_INTERVAL_SECONDS + " seconds");
            }
            return commandService.sendAsync(trackerId, command);
        } catch (RuntimeException exception) {
            return failedFuture(exception);
        }
    }
}
