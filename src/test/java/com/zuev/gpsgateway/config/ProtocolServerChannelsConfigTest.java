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
        assertEquals(1, mangoServerChannelConfig.port());
        assertSame(mockedMangoProtocolChannelInitializer, mangoServerChannelConfig.childChannelInitializer());
    }

    @Test
    public void cherryServerChannelConfigShouldBeCreated() {
        assertEquals("Cherry", cherryServerChannelConfig.protocolName());
        assertEquals(2, cherryServerChannelConfig.port());
        assertSame(mockedCherryProtocolChannelInitializer, cherryServerChannelConfig.childChannelInitializer());
    }

    @Test
    public void limeServerChannelConfigShouldBeCreated() {
        assertEquals("Lime", limeServerChannelConfig.protocolName());
        assertEquals(3, limeServerChannelConfig.port());
        assertSame(mockedLimeProtocolChannelInitializer, limeServerChannelConfig.childChannelInitializer());
    }
}
