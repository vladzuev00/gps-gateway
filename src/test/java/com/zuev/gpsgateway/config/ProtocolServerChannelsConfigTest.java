package com.zuev.gpsgateway.config;

import com.zuev.gpsgateway.channelinitializer.cherry.CherryProtocolChannelInitializer;
import com.zuev.gpsgateway.channelinitializer.lime.LimeProtocolChannelInitializer;
import com.zuev.gpsgateway.channelinitializer.mango.MangoProtocolChannelInitializer;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

@SpringBootTest
public final class ProtocolServerChannelsConfigTest {

    @Autowired
    @Qualifier("mangoServerChannelConfig")
    private ProtocolServerChannelConfig mangoConfig;

    @Autowired
    @Qualifier("cherryServerChannelConfig")
    private ProtocolServerChannelConfig cherryConfig;

    @Autowired
    @Qualifier("limeServerChannelConfig")
    private ProtocolServerChannelConfig limeConfig;

    @Autowired
    private MangoProtocolChannelInitializer mangoInitializer;

    @Autowired
    private CherryProtocolChannelInitializer cherryInitializer;

    @Autowired
    private LimeProtocolChannelInitializer limeInitializer;

    @Test
    public void protocolServerChannelConfigsShouldBeCreated() {
        assertEquals("Mango", mangoConfig.protocolName());
        assertEquals(1, mangoConfig.port());
        assertSame(mangoInitializer, mangoConfig.childChannelInitializer());

        assertEquals("Cherry", cherryConfig.protocolName());
        assertEquals(2, cherryConfig.port());
        assertSame(cherryInitializer, cherryConfig.childChannelInitializer());

        assertEquals("Lime", limeConfig.protocolName());
        assertEquals(3, limeConfig.port());
        assertSame(limeInitializer, limeConfig.childChannelInitializer());
    }
}
