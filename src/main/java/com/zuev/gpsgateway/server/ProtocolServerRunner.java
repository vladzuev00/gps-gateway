package com.zuev.gpsgateway.server;

import com.zuev.gpsgateway.channelinitializer.base.ProtocolChannelInitializer;
import com.zuev.gpsgateway.channelinitializer.mango.MangoProtocolChannelInitializer;
import com.zuev.gpsgateway.channelinitializer.cherry.CherryProtocolChannelInitializer;
import com.zuev.gpsgateway.channelinitializer.lime.LimeProtocolChannelInitializer;
import com.zuev.gpsgateway.config.GpsServerProperties;
import io.netty.bootstrap.ServerBootstrap;
import io.netty.channel.Channel;
import io.netty.channel.ChannelFuture;
import io.netty.channel.EventLoopGroup;
import io.netty.channel.MultiThreadIoEventLoopGroup;
import io.netty.channel.nio.NioIoHandler;
import io.netty.channel.socket.nio.NioServerSocketChannel;
import io.netty.util.concurrent.Future;
import jakarta.annotation.PreDestroy;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Component
@ConditionalOnProperty(
        prefix = "gps-server",
        name = "enabled",
        havingValue = "true",
        matchIfMissing = true
)
public final class ProtocolServerRunner implements ApplicationRunner {
    private final GpsServerProperties properties;
    private final MangoProtocolChannelInitializer mangoChannelInitializer;
    private final CherryProtocolChannelInitializer cherryChannelInitializer;
    private final LimeProtocolChannelInitializer limeChannelInitializer;
    private final List<Channel> serverChannels = new ArrayList<>();

    private EventLoopGroup boss;
    private EventLoopGroup worker;

    public ProtocolServerRunner(
            GpsServerProperties properties,
            MangoProtocolChannelInitializer mangoChannelInitializer,
            CherryProtocolChannelInitializer cherryChannelInitializer,
            LimeProtocolChannelInitializer limeChannelInitializer
    ) {
        this.properties = properties;
        this.mangoChannelInitializer = mangoChannelInitializer;
        this.cherryChannelInitializer = cherryChannelInitializer;
        this.limeChannelInitializer = limeChannelInitializer;
    }

    @Override
    public synchronized void run(ApplicationArguments args) {
        if (boss != null || worker != null) {
            throw new IllegalStateException("Protocol servers have already been started");
        }

        try {
            boss = new MultiThreadIoEventLoopGroup(
                    properties.bossEventLoopCount(),
                    NioIoHandler.newFactory()
            );
            worker = new MultiThreadIoEventLoopGroup(
                    properties.workerEventLoopCount(),
                    NioIoHandler.newFactory()
            );

            ServerBootstrap bootstrap = new ServerBootstrap()
                    .group(boss, worker)
                    .channel(NioServerSocketChannel.class);

            bind(
                    bootstrap,
                    "Mango",
                    properties.protocols().mango().port(),
                    mangoChannelInitializer
            );
            bind(
                    bootstrap,
                    "Cherry",
                    properties.protocols().cherry().port(),
                    cherryChannelInitializer
            );
            bind(
                    bootstrap,
                    "Lime",
                    properties.protocols().lime().port(),
                    limeChannelInitializer
            );
        } catch (RuntimeException | Error exception) {
            try {
                close();
            } catch (RuntimeException | Error shutdownException) {
                exception.addSuppressed(shutdownException);
            }
            throw exception;
        }
    }

    private void bind(
            ServerBootstrap bootstrap,
            String protocolName,
            int port,
            ProtocolChannelInitializer channelInitializer
    ) {
        ChannelFuture bindFuture = bootstrap
                .childHandler(channelInitializer)
                .bind(port);

        serverChannels.add(bindFuture.channel());

        bindFuture.awaitUninterruptibly();
        if (!bindFuture.isSuccess()) {
            throw new IllegalStateException(
                    "Failed to start %s server on port %d"
                            .formatted(protocolName, port),
                    bindFuture.cause()
            );
        }

        log.info("{} server started on port {}", protocolName, port);
    }

    @PreDestroy
    public synchronized void close() {
        try {
            closeServerChannels();
        } finally {
            shutdownEventLoopGroups();
        }
    }

    private void closeServerChannels() {
        List<ChannelFuture> closeFutures = serverChannels.stream()
                .map(Channel::close)
                .toList();

        try {
            closeFutures.forEach(ChannelFuture::syncUninterruptibly);
        } finally {
            serverChannels.clear();
        }
    }

    private void shutdownEventLoopGroups() {
        Future<?> bossShutdown = boss != null
                ? boss.shutdownGracefully()
                : null;
        Future<?> workerShutdown = worker != null
                ? worker.shutdownGracefully()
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
                boss = null;
                worker = null;
            }
        }
    }
}
