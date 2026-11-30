package com.zuev.gpsgateway.channelinitializer.base;

import com.zuev.gpsgateway.decoder.base.ProtocolDecoder;
import com.zuev.gpsgateway.encoder.base.ProtocolEncoder;
import com.zuev.gpsgateway.exceptionhandler.base.ExceptionHandler;
import com.zuev.gpsgateway.handler.base.ProtocolHandler;
import io.netty.channel.ChannelInitializer;
import io.netty.channel.socket.SocketChannel;
import io.netty.handler.timeout.ReadTimeoutHandler;
import lombok.RequiredArgsConstructor;

import java.time.Duration;

import static java.util.concurrent.TimeUnit.MILLISECONDS;

@RequiredArgsConstructor
public abstract class ProtocolChannelInitializer extends ChannelInitializer<SocketChannel> {
    private final Duration readTimeout;

    @Override
    protected final void initChannel(SocketChannel channel) {
        channel.pipeline()
                .addLast(createReadTimeoutHandler())
                .addLast(createProtocolDecoder())
                .addLast(createProtocolEncoder())
                .addLast(createProtocolHandler())
                .addLast(createExceptionHandler());
    }

    protected abstract ProtocolDecoder<?> createProtocolDecoder();

    protected abstract ProtocolEncoder createProtocolEncoder();

    protected abstract ProtocolHandler createProtocolHandler();

    protected abstract ExceptionHandler createExceptionHandler();

    private ReadTimeoutHandler createReadTimeoutHandler() {
        return new ReadTimeoutHandler(readTimeout.toMillis(), MILLISECONDS);
    }
}
