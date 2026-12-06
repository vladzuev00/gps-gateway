package com.zuev.gpsgateway.server;

import com.zuev.gpsgateway.config.ProtocolServerChannelConfig;
import com.zuev.gpsgateway.exception.ServerChannelCreationException;
import com.zuev.gpsgateway.properties.GpsServerProperties;
import io.netty.bootstrap.ServerBootstrap;
import io.netty.channel.ChannelFuture;
import io.netty.channel.EventLoopGroup;
import io.netty.channel.MultiThreadIoEventLoopGroup;
import io.netty.channel.ServerChannel;
import io.netty.channel.nio.NioIoHandler;
import io.netty.channel.socket.nio.NioServerSocketChannel;
import io.netty.util.concurrent.Future;
import io.netty.util.concurrent.GlobalEventExecutor;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.SmartLifecycle;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(prefix = "gps-server", name = "enabled", havingValue = "true")
public final class GpsServer implements SmartLifecycle {
    private static final Future<Void> SUCCEEDED_FUTURE = GlobalEventExecutor.INSTANCE.newSucceededFuture(null);

    private final GpsServerProperties properties;
    private final List<ProtocolServerChannelConfig> serverChannelConfigs;
    private final List<ServerChannel> serverChannels = new ArrayList<>();
    private EventLoopGroup bossEventLoopGroup;
    private EventLoopGroup workerEventLoopGroup;

    @Override
    public synchronized void start() {
        try {
            if (isRunning()) {
                return;
            }
            bossEventLoopGroup = createBossEventLoopGroup();
            workerEventLoopGroup = createWorkerEventLoopGroup();
            ServerBootstrap serverBootstrap = createServerBootstrap();
            serverChannelConfigs.forEach(c -> serverChannels.add(createServerChannel(serverBootstrap, c)));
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
                shutdownEventLoopGroups();
            } finally {
                serverChannels.clear();
                bossEventLoopGroup = null;
                workerEventLoopGroup = null;
            }
        }
    }

    @Override
    public synchronized boolean isRunning() {
        return !serverChannels.isEmpty() && bossEventLoopGroup != null && workerEventLoopGroup != null;
    }

    private EventLoopGroup createBossEventLoopGroup() {
        return new MultiThreadIoEventLoopGroup(properties.bossEventLoopCount(), NioIoHandler.newFactory());
    }

    private EventLoopGroup createWorkerEventLoopGroup() {
        return new MultiThreadIoEventLoopGroup(properties.workerEventLoopCount(), NioIoHandler.newFactory());
    }

    private ServerBootstrap createServerBootstrap() {
        return new ServerBootstrap()
                .group(bossEventLoopGroup, workerEventLoopGroup)
                .channel(NioServerSocketChannel.class);
    }

    private List<ServerChannel> createServerChannels() {
        return

                ServerBootstrap serverBootstrap = new ServerBootstrap()
                .group(bossEventLoopGroup, workerEventLoopGroup)
                .channel(NioServerSocketChannel.class);
        return serverChannelConfigs.stream()
                .map(config -> createServerChannel(serverBootstrap, config))
                .toList();
    }

    //TODO refactor
    private ServerChannel createServerChannel(ServerBootstrap serverBootstrap, ProtocolServerChannelConfig config) {
        int port = config.port();
        String protocolName = config.protocolName();
        ChannelFuture portBindingFuture = serverBootstrap.childHandler(config.childChannelInitializer()).bind(port);
        if (!portBindingFuture.awaitUninterruptibly().isSuccess()) {
            throw new ServerChannelCreationException(
                    "Failed to bind %s server channel to port %d".formatted(protocolName, port),
                    portBindingFuture.cause()
            );
        }
        log.info("{} server channel bound to port {}", protocolName, port);
        return (ServerChannel) portBindingFuture.channel();
    }

    //TODO refactor
    private void closeServerChannels() {
        serverChannels.stream()
                .map(ServerChannel::close)
                .toList()
                .forEach(ChannelFuture::syncUninterruptibly);
    }

    //TODO refactor
    private void shutdownEventLoopGroups() {
        var bossShutdown = bossEventLoopGroup != null ? bossEventLoopGroup.shutdownGracefully() : SUCCEEDED_FUTURE;
        var workerShutdown = workerEventLoopGroup != null ? workerEventLoopGroup.shutdownGracefully() : SUCCEEDED_FUTURE;
        try {
            bossShutdown.syncUninterruptibly();
        } finally {
            workerShutdown.syncUninterruptibly();
        }
    }
}
