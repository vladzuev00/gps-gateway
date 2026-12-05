package com.zuev.gpsgateway.channelinitializer.mango;

import com.zuev.gpsgateway.properties.GpsServerProperties;
import com.zuev.gpsgateway.properties.GpsServerProperties.ProtocolProperties;
import com.zuev.gpsgateway.properties.GpsServerProperties.ProtocolsProperties;
import com.zuev.gpsgateway.decoder.mango.MangoProtocolDecoder;
import com.zuev.gpsgateway.decoder.mango.pkg.MangoPackageDecoder;
import com.zuev.gpsgateway.encoder.base.ProtocolEncoder;
import com.zuev.gpsgateway.encoder.mango.pkg.MangoPackageEncoder;
import com.zuev.gpsgateway.exceptionhandler.mango.MangoExceptionHandler;
import com.zuev.gpsgateway.handler.base.ProtocolHandler;
import com.zuev.gpsgateway.handler.base.pkg.PackageHandler;
import com.zuev.gpsgateway.handler.mango.pkg.MangoBlackBoxPackageHandler;
import com.zuev.gpsgateway.handler.mango.pkg.MangoDataPackageHandler;
import com.zuev.gpsgateway.handler.mango.pkg.MangoLoginPackageHandler;
import com.zuev.gpsgateway.handler.mango.pkg.MangoPingPackageHandler;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.util.ReflectionTestUtils.getField;

@ExtendWith(MockitoExtension.class)
public final class MangoProtocolChannelInitializerTest {

    @Mock
    private MangoPackageDecoder mockedFirstPackageDecoder;

    @Mock
    private MangoPackageDecoder mockedSecondPackageDecoder;

    @Mock
    private MangoPackageEncoder<?> mockedFirstPackageEncoder;

    @Mock
    private MangoPackageEncoder<?> mockedSecondPackageEncoder;

    @Mock
    private MangoLoginPackageHandler mockedLoginPackageHandler;

    @Mock
    private MangoPingPackageHandler mockedPingPackageHandler;

    @Mock
    private MangoDataPackageHandler mockedDataPackageHandler;

    @Mock
    private MangoBlackBoxPackageHandler mockedBlackBoxPackageHandler;

    private MangoProtocolChannelInitializer initializer;

    @BeforeEach
    public void initializeInitializer() {
        initializer = new MangoProtocolChannelInitializer(
                new GpsServerProperties(
                        Integer.MAX_VALUE,
                        Integer.MAX_VALUE,
                        new ProtocolsProperties(new ProtocolProperties(Integer.MAX_VALUE, null), null, null)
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
        MangoProtocolDecoder actual = initializer.createProtocolDecoder();
        assertNotNull(actual);
        assertNotSame(actual, initializer.createProtocolDecoder());

        List<MangoPackageDecoder> actualPackageDecoders = getPackageDecoders(actual);
        var expectedPackageDecoders = List.of(mockedFirstPackageDecoder, mockedSecondPackageDecoder);
        assertEquals(expectedPackageDecoders, actualPackageDecoders);
    }

    @Test
    public void protocolEncoderShouldBeCreated() {
        ProtocolEncoder actual = initializer.createProtocolEncoder();
        assertNotNull(actual);
        assertNotSame(actual, initializer.createProtocolEncoder());

        List<MangoPackageEncoder<?>> actualPackageEncoders = getPackageEncoders(actual);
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
        MangoExceptionHandler actual = initializer.createExceptionHandler();
        assertNotNull(actual);
        assertNotSame(actual, initializer.createExceptionHandler());
    }

    @SuppressWarnings("unchecked")
    private List<MangoPackageDecoder> getPackageDecoders(MangoProtocolDecoder protocolDecoder) {
        return (List<MangoPackageDecoder>) getField(protocolDecoder, "packageDecoders");
    }

    @SuppressWarnings("unchecked")
    private List<MangoPackageEncoder<?>> getPackageEncoders(ProtocolEncoder protocolEncoder) {
        return (List<MangoPackageEncoder<?>>) getField(protocolEncoder, "packageEncoders");
    }

    @SuppressWarnings("unchecked")
    private List<PackageHandler<?>> getPackageHandlers(ProtocolHandler protocolHandler) {
        return (List<PackageHandler<?>>) getField(protocolHandler, "packageHandlers");
    }
}
