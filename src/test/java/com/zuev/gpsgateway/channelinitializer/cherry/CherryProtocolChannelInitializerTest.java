package com.zuev.gpsgateway.channelinitializer.cherry;

import com.zuev.gpsgateway.properties.GpsServerProperties;
import com.zuev.gpsgateway.properties.GpsServerProperties.ProtocolProperties;
import com.zuev.gpsgateway.properties.GpsServerProperties.ProtocolsProperties;
import com.zuev.gpsgateway.decoder.cherry.CherryProtocolDecoder;
import com.zuev.gpsgateway.decoder.cherry.pkg.CherryPackageDecoder;
import com.zuev.gpsgateway.encoder.base.ProtocolEncoder;
import com.zuev.gpsgateway.encoder.cherry.pkg.CherryPackageEncoder;
import com.zuev.gpsgateway.exceptionhandler.cherry.CherryExceptionHandler;
import com.zuev.gpsgateway.handler.base.ProtocolHandler;
import com.zuev.gpsgateway.handler.base.pkg.PackageHandler;
import com.zuev.gpsgateway.handler.cherry.pkg.CherryBlackBoxPackageHandler;
import com.zuev.gpsgateway.handler.cherry.pkg.CherryDataPackageHandler;
import com.zuev.gpsgateway.handler.cherry.pkg.CherryLoginPackageHandler;
import com.zuev.gpsgateway.handler.cherry.pkg.CherryPingPackageHandler;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.util.ReflectionTestUtils.getField;

@ExtendWith(MockitoExtension.class)
public final class CherryProtocolChannelInitializerTest {

    @Mock
    private CherryPackageDecoder mockedFirstPackageDecoder;

    @Mock
    private CherryPackageDecoder mockedSecondPackageDecoder;

    @Mock
    private CherryPackageEncoder<?> mockedFirstPackageEncoder;

    @Mock
    private CherryPackageEncoder<?> mockedSecondPackageEncoder;

    @Mock
    private CherryLoginPackageHandler mockedLoginPackageHandler;

    @Mock
    private CherryPingPackageHandler mockedPingPackageHandler;

    @Mock
    private CherryDataPackageHandler mockedDataPackageHandler;

    @Mock
    private CherryBlackBoxPackageHandler mockedBlackBoxPackageHandler;

    private CherryProtocolChannelInitializer initializer;

    @BeforeEach
    public void initializeInitializer() {
        initializer = new CherryProtocolChannelInitializer(
                new GpsServerProperties(
                        Integer.MAX_VALUE,
                        Integer.MAX_VALUE,
                        new ProtocolsProperties(null, new ProtocolProperties(Integer.MAX_VALUE, null), null)
                ),
                List.of(mockedFirstPackageDecoder, mockedSecondPackageDecoder),
                List.of(mockedFirstPackageEncoder, mockedSecondPackageEncoder),
                mockedLoginPackageHandler,
                mockedPingPackageHandler,
                mockedDataPackageHandler,
                mockedBlackBoxPackageHandler
        );
    }

    @Test
    public void protocolDecoderShouldBeCreated() {
        CherryProtocolDecoder actual = initializer.createProtocolDecoder();
        assertNotNull(actual);
        assertNotSame(actual, initializer.createProtocolDecoder());

        List<CherryPackageDecoder> actualPackageDecoders = getPackageDecoders(actual);
        var expectedPackageDecoders = List.of(mockedFirstPackageDecoder, mockedSecondPackageDecoder);
        assertEquals(expectedPackageDecoders, actualPackageDecoders);
    }

    @Test
    public void protocolEncoderShouldBeCreated() {
        ProtocolEncoder actual = initializer.createProtocolEncoder();
        assertNotNull(actual);
        assertNotSame(actual, initializer.createProtocolEncoder());

        List<CherryPackageEncoder<?>> actualPackageEncoders = getPackageEncoders(actual);
        var expectedPackageEncoders = List.of(mockedFirstPackageEncoder, mockedSecondPackageEncoder);
        assertEquals(expectedPackageEncoders, actualPackageEncoders);
    }

    @Test
    public void protocolHandlerShouldBeCreated() {
        ProtocolHandler actual = initializer.createProtocolHandler();
        assertNotNull(actual);
        assertNotSame(actual, initializer.createProtocolHandler());

        List<PackageHandler<?>> actualPackageHandlers = getPackageHandlers(actual);
        List<PackageHandler<?>> expectedPackageHandlers = List.of(
                mockedLoginPackageHandler,
                mockedPingPackageHandler,
                mockedDataPackageHandler,
                mockedBlackBoxPackageHandler
        );
        assertEquals(expectedPackageHandlers, actualPackageHandlers);
    }

    @Test
    public void exceptionHandlerShouldBeCreated() {
        CherryExceptionHandler actual = initializer.createExceptionHandler();
        assertNotNull(actual);
        assertNotSame(actual, initializer.createExceptionHandler());
    }

    @SuppressWarnings("unchecked")
    private List<CherryPackageDecoder> getPackageDecoders(CherryProtocolDecoder protocolDecoder) {
        return (List<CherryPackageDecoder>) getField(protocolDecoder, "packageDecoders");
    }

    @SuppressWarnings("unchecked")
    private List<CherryPackageEncoder<?>> getPackageEncoders(ProtocolEncoder protocolEncoder) {
        return (List<CherryPackageEncoder<?>>) getField(protocolEncoder, "packageEncoders");
    }

    @SuppressWarnings("unchecked")
    private List<PackageHandler<?>> getPackageHandlers(ProtocolHandler protocolHandler) {
        return (List<PackageHandler<?>>) getField(protocolHandler, "packageHandlers");
    }
}
