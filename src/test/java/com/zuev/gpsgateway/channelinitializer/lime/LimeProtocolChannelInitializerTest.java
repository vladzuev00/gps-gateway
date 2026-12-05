package com.zuev.gpsgateway.channelinitializer.lime;

import com.zuev.gpsgateway.properties.GpsServerProperties;
import com.zuev.gpsgateway.properties.GpsServerProperties.ProtocolProperties;
import com.zuev.gpsgateway.properties.GpsServerProperties.ProtocolsProperties;
import com.zuev.gpsgateway.decoder.lime.LimeProtocolDecoder;
import com.zuev.gpsgateway.decoder.lime.pkg.LimePackageDecoder;
import com.zuev.gpsgateway.encoder.base.ProtocolEncoder;
import com.zuev.gpsgateway.encoder.lime.pkg.LimePackageEncoder;
import com.zuev.gpsgateway.exceptionhandler.lime.LimeExceptionHandler;
import com.zuev.gpsgateway.handler.base.ProtocolHandler;
import com.zuev.gpsgateway.handler.base.pkg.PackageHandler;
import com.zuev.gpsgateway.handler.lime.pkg.LimeDataPackageHandler;
import com.zuev.gpsgateway.handler.lime.pkg.LimeLoginPackageHandler;
import com.zuev.gpsgateway.handler.lime.pkg.LimePingPackageHandler;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.util.ReflectionTestUtils.getField;

@ExtendWith(MockitoExtension.class)
public final class LimeProtocolChannelInitializerTest {

    @Mock
    private LimePackageDecoder mockedFirstPackageDecoder;

    @Mock
    private LimePackageDecoder mockedSecondPackageDecoder;

    @Mock
    private LimePackageEncoder<?> mockedFirstPackageEncoder;

    @Mock
    private LimePackageEncoder<?> mockedSecondPackageEncoder;

    @Mock
    private LimeLoginPackageHandler mockedLoginPackageHandler;

    @Mock
    private LimePingPackageHandler mockedPingPackageHandler;

    @Mock
    private LimeDataPackageHandler mockedDataPackageHandler;

    private LimeProtocolChannelInitializer initializer;

    @BeforeEach
    public void initializeInitializer() {
        initializer = new LimeProtocolChannelInitializer(
                new GpsServerProperties(
                        Integer.MAX_VALUE,
                        Integer.MAX_VALUE,
                        new ProtocolsProperties(null, null, new ProtocolProperties(Integer.MAX_VALUE, null))
                ),
                List.of(mockedFirstPackageDecoder, mockedSecondPackageDecoder),
                List.of(mockedFirstPackageEncoder, mockedSecondPackageEncoder),
                mockedLoginPackageHandler,
                mockedPingPackageHandler,
                mockedDataPackageHandler
        );
    }

    @Test
    public void protocolDecoderShouldBeCreated() {
        LimeProtocolDecoder actual = initializer.createProtocolDecoder();
        assertNotNull(actual);
        assertNotSame(actual, initializer.createProtocolDecoder());

        List<LimePackageDecoder> actualPackageDecoders = getPackageDecoders(actual);
        var expectedPackageDecoders = List.of(mockedFirstPackageDecoder, mockedSecondPackageDecoder);
        assertEquals(expectedPackageDecoders, actualPackageDecoders);
    }

    @Test
    public void protocolEncoderShouldBeCreated() {
        ProtocolEncoder actual = initializer.createProtocolEncoder();
        assertNotNull(actual);
        assertNotSame(actual, initializer.createProtocolEncoder());

        List<LimePackageEncoder<?>> actualPackageEncoders = getPackageEncoders(actual);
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
                mockedDataPackageHandler
        );
        assertEquals(expectedPackageHandlers, actualPackageHandlers);
    }

    @Test
    public void exceptionHandlerShouldBeCreated() {
        LimeExceptionHandler actual = initializer.createExceptionHandler();
        assertNotNull(actual);
        assertNotSame(actual, initializer.createExceptionHandler());
    }

    @SuppressWarnings("unchecked")
    private List<LimePackageDecoder> getPackageDecoders(LimeProtocolDecoder protocolDecoder) {
        return (List<LimePackageDecoder>) getField(protocolDecoder, "packageDecoders");
    }

    @SuppressWarnings("unchecked")
    private List<LimePackageEncoder<?>> getPackageEncoders(ProtocolEncoder protocolEncoder) {
        return (List<LimePackageEncoder<?>>) getField(protocolEncoder, "packageEncoders");
    }

    @SuppressWarnings("unchecked")
    private List<PackageHandler<?>> getPackageHandlers(ProtocolHandler protocolHandler) {
        return (List<PackageHandler<?>>) getField(protocolHandler, "packageHandlers");
    }
}
