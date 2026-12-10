package com.zuev.gpsgateway.config;

import com.zuev.gpsgateway.model.Message;
import org.apache.avro.util.ClassSecurityValidator;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

public final class AvroConfigTest {
    private final AvroConfig config = new AvroConfig();

    @Test
    public void trustedClassesShouldBeRegistered() {
        ClassSecurityValidator.ClassSecurityPredicate previousGlobal = ClassSecurityValidator.getGlobal();
        try {
            ClassSecurityValidator.setGlobal(type -> false);
            config.registerTrustedClasses();
            assertTrue(ClassSecurityValidator.getGlobal().isTrusted(Message.class));
        } finally {
            ClassSecurityValidator.setGlobal(previousGlobal);
        }
    }
}
