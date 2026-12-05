package com.zuev.gpsgateway.config;

import com.zuev.gpsgateway.channelinitializer.cherry.CherryProtocolChannelInitializer;
import com.zuev.gpsgateway.channelinitializer.lime.LimeProtocolChannelInitializer;
import com.zuev.gpsgateway.channelinitializer.mango.MangoProtocolChannelInitializer;
import com.zuev.gpsgateway.properties.GpsServerProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@RequiredArgsConstructor
public class ProtocolServerChannelsConfig {
    private final GpsServerProperties properties;

    @Bean
    public ProtocolServerChannelConfig mangoServerChannelConfig(MangoProtocolChannelInitializer childChannelInitializer) {
        return new ProtocolServerChannelConfig("Mango", properties.protocols().mango().port(), childChannelInitializer);
    }

    @Bean
    public ProtocolServerChannelConfig cherryServerChannelConfig(CherryProtocolChannelInitializer childChannelInitializer) {
        return new ProtocolServerChannelConfig("Cherry", properties.protocols().cherry().port(), childChannelInitializer);
    }

    @Bean
    public ProtocolServerChannelConfig limeServerChannelConfig(LimeProtocolChannelInitializer childChannelInitializer) {
        return new ProtocolServerChannelConfig("Lime", properties.protocols().lime().port(), childChannelInitializer);
    }
}
