package com.zuev.gpsgateway.server;

import com.zuev.gpsgateway.config.GpsServerProperties;
import io.netty.channel.EventLoopGroup;
import io.netty.channel.MultiThreadIoEventLoopGroup;
import io.netty.channel.nio.NioIoHandler;
import io.netty.util.concurrent.Future;
import jakarta.annotation.PreDestroy;
import lombok.Getter;
import org.springframework.stereotype.Component;

@Getter
@Component
public final class ServerEventLoopGroups implements AutoCloseable {
    private final EventLoopGroup boss;
    private final EventLoopGroup worker;

    public ServerEventLoopGroups(GpsServerProperties properties) {
        this.boss = new MultiThreadIoEventLoopGroup(properties.bossEventLoopCount(), NioIoHandler.newFactory());
        this.worker = new MultiThreadIoEventLoopGroup(properties.workerEventLoopCount(), NioIoHandler.newFactory());
    }

    @Override
    @PreDestroy
    public void close() {
        Future<?> bossShutdown = boss.shutdownGracefully();
        Future<?> workerShutdown = worker.shutdownGracefully();
        bossShutdown.syncUninterruptibly();
        workerShutdown.syncUninterruptibly();
    }
}
