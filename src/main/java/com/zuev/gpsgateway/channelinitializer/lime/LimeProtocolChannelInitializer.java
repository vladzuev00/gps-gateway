package com.zuev.gpsgateway.channelinitializer.lime;

import com.zuev.gpsgateway.channelinitializer.base.ProtocolChannelInitializer;
import com.zuev.gpsgateway.properties.GpsServerProperties;
import com.zuev.gpsgateway.decoder.lime.LimeProtocolDecoder;
import com.zuev.gpsgateway.decoder.lime.pkg.LimePackageDecoder;
import com.zuev.gpsgateway.encoder.base.ProtocolEncoder;
import com.zuev.gpsgateway.encoder.lime.pkg.LimePackageEncoder;
import com.zuev.gpsgateway.exceptionhandler.lime.LimeExceptionHandler;
import com.zuev.gpsgateway.handler.base.ProtocolHandler;
import com.zuev.gpsgateway.handler.lime.pkg.LimeDataPackageHandler;
import com.zuev.gpsgateway.handler.lime.pkg.LimeLoginPackageHandler;
import com.zuev.gpsgateway.handler.lime.pkg.LimePingPackageHandler;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public final class LimeProtocolChannelInitializer extends ProtocolChannelInitializer {
    private final List<LimePackageDecoder> packageDecoders;
    private final List<LimePackageEncoder<?>> packageEncoders;
    private final LimeLoginPackageHandler loginPackageHandler;
    private final LimePingPackageHandler pingPackageHandler;
    private final LimeDataPackageHandler dataPackageHandler;

    public LimeProtocolChannelInitializer(GpsServerProperties properties,
                                          List<LimePackageDecoder> packageDecoders,
                                          List<LimePackageEncoder<?>> packageEncoders,
                                          LimeLoginPackageHandler loginPackageHandler,
                                          LimePingPackageHandler pingPackageHandler,
                                          LimeDataPackageHandler dataPackageHandler) {
        super(properties.protocols().lime().readTimeout());
        this.packageDecoders = packageDecoders;
        this.packageEncoders = packageEncoders;
        this.loginPackageHandler = loginPackageHandler;
        this.pingPackageHandler = pingPackageHandler;
        this.dataPackageHandler = dataPackageHandler;
    }

    @Override
    protected LimeProtocolDecoder createProtocolDecoder() {
        return new LimeProtocolDecoder(packageDecoders);
    }

    @Override
    protected ProtocolEncoder createProtocolEncoder() {
        return new ProtocolEncoder(packageEncoders);
    }

    @Override
    protected ProtocolHandler createProtocolHandler() {
        return new ProtocolHandler(List.of(loginPackageHandler, pingPackageHandler, dataPackageHandler));
    }

    @Override
    protected LimeExceptionHandler createExceptionHandler() {
        return new LimeExceptionHandler();
    }
}
