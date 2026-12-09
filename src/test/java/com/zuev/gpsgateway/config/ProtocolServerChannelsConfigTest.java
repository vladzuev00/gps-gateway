package com.zuev.gpsgateway.config;

import com.zuev.gpsgateway.base.AbstractSpringBootTest;
import com.zuev.gpsgateway.channelinitializer.cherry.CherryProtocolChannelInitializer;
import com.zuev.gpsgateway.channelinitializer.lime.LimeProtocolChannelInitializer;
import com.zuev.gpsgateway.channelinitializer.mango.MangoProtocolChannelInitializer;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

public final class ProtocolServerChannelsConfigTest extends AbstractSpringBootTest {

    @Autowired
    @Qualifier("mangoServerChannelConfig")
    private ProtocolServerChannelConfig mangoServerChannelConfig;

    @Autowired
    @Qualifier("cherryServerChannelConfig")
    private ProtocolServerChannelConfig cherryServerChannelConfig;

    @Autowired
    @Qualifier("limeServerChannelConfig")
    private ProtocolServerChannelConfig limeServerChannelConfig;

    @Autowired
    private MangoProtocolChannelInitializer mockedMangoProtocolChannelInitializer;

    @Autowired
    private CherryProtocolChannelInitializer mockedCherryProtocolChannelInitializer;

    @Autowired
    private LimeProtocolChannelInitializer mockedLimeProtocolChannelInitializer;

    @Test
    public void mangoServerChannelConfigShouldBeCreated() {
        assertEquals("Mango", mangoServerChannelConfig.protocolName());
        assertEquals(1000, mangoServerChannelConfig.port());
        assertSame(mockedMangoProtocolChannelInitializer, mangoServerChannelConfig.childChannelInitializer());
    }

    @Test
    public void cherryServerChannelConfigShouldBeCreated() {
        assertEquals("Cherry", cherryServerChannelConfig.protocolName());
        assertEquals(1001, cherryServerChannelConfig.port());
        assertSame(mockedCherryProtocolChannelInitializer, cherryServerChannelConfig.childChannelInitializer());
    }

    @Test
    public void limeServerChannelConfigShouldBeCreated() {
        assertEquals("Lime", limeServerChannelConfig.protocolName());
        assertEquals(1002, limeServerChannelConfig.port());
        assertSame(mockedLimeProtocolChannelInitializer, limeServerChannelConfig.childChannelInitializer());
    }
}
