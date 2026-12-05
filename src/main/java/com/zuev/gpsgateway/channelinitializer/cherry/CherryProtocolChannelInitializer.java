package com.zuev.gpsgateway.channelinitializer.cherry;

import com.zuev.gpsgateway.channelinitializer.base.ProtocolChannelInitializer;
import com.zuev.gpsgateway.properties.GpsServerProperties;
import com.zuev.gpsgateway.decoder.cherry.CherryProtocolDecoder;
import com.zuev.gpsgateway.decoder.cherry.pkg.CherryPackageDecoder;
import com.zuev.gpsgateway.encoder.base.ProtocolEncoder;
import com.zuev.gpsgateway.encoder.cherry.pkg.CherryPackageEncoder;
import com.zuev.gpsgateway.exceptionhandler.cherry.CherryExceptionHandler;
import com.zuev.gpsgateway.handler.base.ProtocolHandler;
import com.zuev.gpsgateway.handler.cherry.pkg.CherryBlackBoxPackageHandler;
import com.zuev.gpsgateway.handler.cherry.pkg.CherryDataPackageHandler;
import com.zuev.gpsgateway.handler.cherry.pkg.CherryLoginPackageHandler;
import com.zuev.gpsgateway.handler.cherry.pkg.CherryPingPackageHandler;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public final class CherryProtocolChannelInitializer extends ProtocolChannelInitializer {
    private final List<CherryPackageDecoder> packageDecoders;
    private final List<CherryPackageEncoder<?>> packageEncoders;
    private final CherryLoginPackageHandler loginPackageHandler;
    private final CherryPingPackageHandler pingPackageHandler;
    private final CherryDataPackageHandler dataPackageHandler;
    private final CherryBlackBoxPackageHandler blackBoxPackageHandler;

    public CherryProtocolChannelInitializer(GpsServerProperties properties,
                                            List<CherryPackageDecoder> packageDecoders,
                                            List<CherryPackageEncoder<?>> packageEncoders,
                                            CherryLoginPackageHandler loginPackageHandler,
                                            CherryPingPackageHandler pingPackageHandler,
                                            CherryDataPackageHandler dataPackageHandler,
                                            CherryBlackBoxPackageHandler blackBoxPackageHandler) {
        super(properties.protocols().cherry().readTimeout());
        this.packageDecoders = packageDecoders;
        this.packageEncoders = packageEncoders;
        this.loginPackageHandler = loginPackageHandler;
        this.pingPackageHandler = pingPackageHandler;
        this.dataPackageHandler = dataPackageHandler;
        this.blackBoxPackageHandler = blackBoxPackageHandler;
    }

    @Override
    protected CherryProtocolDecoder createProtocolDecoder() {
        return new CherryProtocolDecoder(packageDecoders);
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
    protected CherryExceptionHandler createExceptionHandler() {
        return new CherryExceptionHandler();
    }
}
