package com.zuev.gpsgateway.channelinitializer.mango;

import com.zuev.gpsgateway.channelinitializer.base.ProtocolChannelInitializer;
import com.zuev.gpsgateway.properties.GpsServerProperties;
import com.zuev.gpsgateway.decoder.mango.MangoProtocolDecoder;
import com.zuev.gpsgateway.decoder.mango.pkg.MangoPackageDecoder;
import com.zuev.gpsgateway.encoder.base.ProtocolEncoder;
import com.zuev.gpsgateway.encoder.mango.pkg.MangoPackageEncoder;
import com.zuev.gpsgateway.exceptionhandler.mango.MangoExceptionHandler;
import com.zuev.gpsgateway.handler.base.ProtocolHandler;
import com.zuev.gpsgateway.handler.mango.pkg.MangoBlackBoxPackageHandler;
import com.zuev.gpsgateway.handler.mango.pkg.MangoDataPackageHandler;
import com.zuev.gpsgateway.handler.mango.pkg.MangoLoginPackageHandler;
import com.zuev.gpsgateway.handler.mango.pkg.MangoPingPackageHandler;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public final class MangoProtocolChannelInitializer extends ProtocolChannelInitializer {
    private final List<MangoPackageDecoder> packageDecoders;
    private final List<MangoPackageEncoder<?>> packageEncoders;
    private final MangoLoginPackageHandler loginPackageHandler;
    private final MangoPingPackageHandler pingPackageHandler;
    private final MangoDataPackageHandler dataPackageHandler;
    private final MangoBlackBoxPackageHandler blackBoxPackageHandler;

    public MangoProtocolChannelInitializer(GpsServerProperties properties,
                                           List<MangoPackageDecoder> packageDecoders,
                                           List<MangoPackageEncoder<?>> packageEncoders,
                                           MangoLoginPackageHandler loginPackageHandler,
                                           MangoPingPackageHandler pingPackageHandler,
                                           MangoDataPackageHandler dataPackageHandler,
                                           MangoBlackBoxPackageHandler blackBoxPackageHandler) {
        super(properties.protocols().mango().readTimeout());
        this.packageDecoders = packageDecoders;
        this.packageEncoders = packageEncoders;
        this.loginPackageHandler = loginPackageHandler;
        this.pingPackageHandler = pingPackageHandler;
        this.dataPackageHandler = dataPackageHandler;
        this.blackBoxPackageHandler = blackBoxPackageHandler;
    }

    @Override
    protected MangoProtocolDecoder createProtocolDecoder() {
        return new MangoProtocolDecoder(packageDecoders);
    }

    @Override
    protected ProtocolEncoder createProtocolEncoder() {
        return new ProtocolEncoder(packageEncoders);
    }

    @Override
    protected ProtocolHandler createProtocolHandler() {
        return new ProtocolHandler(
                List.of(
                        loginPackageHandler,
                        pingPackageHandler,
                        dataPackageHandler,
                        blackBoxPackageHandler
                )
        );
    }

    @Override
    protected MangoExceptionHandler createExceptionHandler() {
        return new MangoExceptionHandler();
    }
}
