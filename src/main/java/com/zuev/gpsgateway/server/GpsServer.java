package com.zuev.gpsgateway.server;

import com.zuev.gpsgateway.channelinitializer.base.ProtocolChannelInitializer;
import com.zuev.gpsgateway.channelinitializer.cherry.CherryProtocolChannelInitializer;
import com.zuev.gpsgateway.channelinitializer.lime.LimeProtocolChannelInitializer;
import com.zuev.gpsgateway.channelinitializer.mango.MangoProtocolChannelInitializer;
import com.zuev.gpsgateway.config.GpsServerProperties;
import io.netty.bootstrap.ServerBootstrap;
import io.netty.channel.ChannelFuture;
import io.netty.channel.EventLoopGroup;
import io.netty.channel.MultiThreadIoEventLoopGroup;
import io.netty.channel.ServerChannel;
import io.netty.channel.nio.NioIoHandler;
import io.netty.channel.socket.nio.NioServerSocketChannel;
import io.netty.util.concurrent.Future;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.SmartLifecycle;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(prefix = "gps-server", name = "enabled", havingValue = "true", matchIfMissing = true)
public final class GpsServer implements SmartLifecycle {
    private final GpsServerProperties properties;
    private final MangoProtocolChannelInitializer mangoChannelInitializer;
    private final CherryProtocolChannelInitializer cherryChannelInitializer;
    private final LimeProtocolChannelInitializer limeChannelInitializer;
    private final List<ServerChannel> serverChannels = new ArrayList<>();
    private EventLoopGroup bossEventLoopGroup;
    private EventLoopGroup workerEventLoopGroup;
    private boolean running;

    @Override
    public synchronized void start() {
        try {
            if (running) {
                return;
            }
            bossEventLoopGroup = new MultiThreadIoEventLoopGroup(properties.bossEventLoopCount(), NioIoHandler.newFactory());
            workerEventLoopGroup = new MultiThreadIoEventLoopGroup(properties.workerEventLoopCount(), NioIoHandler.newFactory());
            ServerBootstrap serverBootstrap = new ServerBootstrap()
                    .group(bossEventLoopGroup, workerEventLoopGroup)
                    .channel(NioServerSocketChannel.class);
            serverChannels.add(createMangoServerChannel(serverBootstrap));
            serverChannels.add(createCherryServerChannel(serverBootstrap));
            serverChannels.add(createLimeServerChannel(serverBootstrap));
            running = true;
        } catch (Throwable exception) {
            try {
                stop();
            } catch (Throwable stopException) {
                exception.addSuppressed(stopException);
            }
            throw exception;
        }
    }

    @Override
    public synchronized void stop() {
        try {
            closeServerChannels();
        } finally {
            try {
                serverChannels.clear();
                shutdownEventLoopGroups();
            } finally {
                running = false;
            }
        }
    }

    @Override
    public synchronized boolean isRunning() {
        return running;
    }

    private ServerChannel createMangoServerChannel(ServerBootstrap serverBootstrap) {
        return createServerChannel(
                serverBootstrap,
                "Mango",
                mangoChannelInitializer,
                properties.protocols().mango().port()
        );
    }

    private ServerChannel createCherryServerChannel(ServerBootstrap serverBootstrap) {
        return createServerChannel(
                serverBootstrap,
                "Cherry",
                cherryChannelInitializer,
                properties.protocols().cherry().port()
        );
    }

    private ServerChannel createLimeServerChannel(ServerBootstrap serverBootstrap) {
        return createServerChannel(
                serverBootstrap,
                "Lime",
                limeChannelInitializer,
                properties.protocols().lime().port()
        );
    }

    private ServerChannel createServerChannel(ServerBootstrap serverBootstrap,
                                              String protocolName,
                                              ProtocolChannelInitializer protocolChannelInitializer,
                                              int port) {
        ChannelFuture bindingFuture = serverBootstrap.childHandler(protocolChannelInitializer).bind(port);
        try {
            bindingFuture.awaitUninterruptibly();
            if (!bindingFuture.isSuccess()) {
                throw new IllegalStateException(
                        "Failed to start %s server on port %d".formatted(protocolName, port),
                        bindingFuture.cause()
                );
            }
            ServerChannel serverChannel = (ServerChannel) bindingFuture.channel();
            log.info("{} server started on port {}", protocolName, port);
            return serverChannel;
        } catch (Throwable exception) {
            try {
                bindingFuture.channel().close().syncUninterruptibly();
            } catch (Throwable closeException) {
                exception.addSuppressed(closeException);
            }
            throw exception;
        }
    }

    private void closeServerChannels() {
        List<ChannelFuture> closeFutures = serverChannels.stream().map(ServerChannel::close).toList();
        closeFutures.forEach(ChannelFuture::syncUninterruptibly);
    }

    private void shutdownEventLoopGroups() {
        Future<?> bossShutdown = bossEventLoopGroup != null
                ? bossEventLoopGroup.shutdownGracefully()
                : null;
        Future<?> workerShutdown = workerEventLoopGroup != null
                ? workerEventLoopGroup.shutdownGracefully()
                : null;

        try {
            if (bossShutdown != null) {
                bossShutdown.syncUninterruptibly();
            }
        } finally {
            try {
                if (workerShutdown != null) {
                    workerShutdown.syncUninterruptibly();
                }
            } finally {
                bossEventLoopGroup = null;
                workerEventLoopGroup = null;
            }
        }
    }
}
