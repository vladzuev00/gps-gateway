package com.zuev.gpsgateway.service;

import com.zuev.gpsgateway.registry.TrackerChannelRegistry;
import io.netty.channel.Channel;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.concurrent.CompletableFuture;

import static java.util.concurrent.CompletableFuture.completedFuture;

@Service
@RequiredArgsConstructor
public final class CommandService {
    private final TrackerChannelRegistry trackerChannelRegistry;

    public CompletableFuture<Void> sendAsync(long trackerId, Object command) {
        return trackerChannelRegistry.findChannel(trackerId)
                .map(channel -> writeAsync(channel, command))
                .orElseGet(() -> completedFuture(null));
    }

    private CompletableFuture<Void> writeAsync(Channel channel, Object command) {
        CompletableFuture<Void> result = new CompletableFuture<>();
        try {
            channel.writeAndFlush(command).addListener(future -> {
                if (future.isSuccess()) {
                    result.complete(null);
                } else if (future.isCancelled()) {
                    result.cancel(false);
                } else {
                    result.completeExceptionally(future.cause());
                }
            });
        } catch (RuntimeException exception) {
            result.completeExceptionally(exception);
        }
        return result;
    }
}
