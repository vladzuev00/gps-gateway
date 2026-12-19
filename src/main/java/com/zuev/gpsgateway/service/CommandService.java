package com.zuev.gpsgateway.service;

import com.zuev.gpsgateway.exception.NoSuitableCommandValidatorException;
import com.zuev.gpsgateway.registry.TrackerChannelRegistry;
import com.zuev.gpsgateway.validator.command.base.CommandValidator;
import io.netty.channel.Channel;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.CompletableFuture;

import static java.util.concurrent.CompletableFuture.completedFuture;
import static java.util.concurrent.CompletableFuture.failedFuture;

@Service
@RequiredArgsConstructor
public final class CommandService {
    private final TrackerChannelRegistry trackerChannelRegistry;
    private final List<CommandValidator<?>> validators;

    public CompletableFuture<Void> sendAsync(long trackerId, Object pkg) {
        try {
            return trackerChannelRegistry.findChannel(trackerId)
                    .map(
                            channel -> {
                                validate(pkg);
                                return writeAsync(channel, pkg);
                            }
                    )
                    .orElseGet(() -> completedFuture(null));
        } catch (RuntimeException exception) {
            return failedFuture(exception);
        }
    }

    private void validate(Object command) {
        CommandValidator<?> validator = validators.stream()
                .filter(candidate -> candidate.isAbleValidate(command))
                .findFirst()
                .orElseThrow(() -> new NoSuitableCommandValidatorException(
                        "No validator found for command: " + command.getClass().getName()
                ));
        validator.validate(command);
    }

    private CompletableFuture<Void> writeAsync(Channel channel, Object command) {
        CompletableFuture<Void> result = new CompletableFuture<>();
        channel.writeAndFlush(command).addListener(future -> {
            if (future.isSuccess()) {
                result.complete(null);
            } else if (future.isCancelled()) {
                result.cancel(false);
            } else {
                result.completeExceptionally(future.cause());
            }
        });
        return result;
    }
}
