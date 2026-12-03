package com.zuev.gpsgateway.server;

import com.zuev.gpsgateway.channelinitializer.base.ProtocolChannelInitializer;
import com.zuev.gpsgateway.channelinitializer.cherry.CherryProtocolChannelInitializer;
import com.zuev.gpsgateway.channelinitializer.lime.LimeProtocolChannelInitializer;
import com.zuev.gpsgateway.channelinitializer.mango.MangoProtocolChannelInitializer;
import com.zuev.gpsgateway.config.GpsServerProperties;
import com.zuev.gpsgateway.exception.ServerChannelCreationException;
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

//TODO refactor
@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(prefix = "gps-server", name = "enabled", havingValue = "true", matchIfMissing = true)
public final class GpsServer implements SmartLifecycle {
    private static final Future<Void> SUCCEEDED_FUTURE = GlobalEventExecutor.INSTANCE.newSucceededFuture(null);

    private final GpsServerProperties properties;
    private final MangoProtocolChannelInitializer mangoChannelInitializer;
    private final CherryProtocolChannelInitializer cherryChannelInitializer;
    private final LimeProtocolChannelInitializer limeChannelInitializer;
    private final List<ServerChannel> serverChannels = new ArrayList<>();
    private EventLoopGroup bossEventLoopGroup;
    private EventLoopGroup workerEventLoopGroup;

    //TODO refactor
    @Override
    public synchronized void start() {
        try {
            if (isRunning()) {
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
        } catch (Throwable exception) {
            try {
                stop();
            } catch (Throwable stopException) {
                exception.addSuppressed(stopException);
            }
            throw exception;
        }
    }

    //TODO refactor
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

    //TODO refactor
    @Override
    public synchronized boolean isRunning() {
        return !serverChannels.isEmpty();
    }

    //TODO refactor
    private ServerChannel createMangoServerChannel(ServerBootstrap serverBootstrap) {
        return createServerChannel(
                serverBootstrap,
                "Mango",
                mangoChannelInitializer,
                properties.protocols().mango().port()
        );
    }

    //TODO refactor
    private ServerChannel createCherryServerChannel(ServerBootstrap serverBootstrap) {
        return createServerChannel(
                serverBootstrap,
                "Cherry",
                cherryChannelInitializer,
                properties.protocols().cherry().port()
        );
    }

    //TODO refactor
    private ServerChannel createLimeServerChannel(ServerBootstrap serverBootstrap) {
        return createServerChannel(
                serverBootstrap,
                "Lime",
                limeChannelInitializer,
                properties.protocols().lime().port()
        );
    }

    //TODO refactor
    private ServerChannel createServerChannel(ServerBootstrap serverBootstrap,
                                              String protocolName,
                                              ProtocolChannelInitializer childChannelInitializer,
                                              int port) {
        ChannelFuture portBindingFuture = serverBootstrap.childHandler(childChannelInitializer).bind(port);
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
