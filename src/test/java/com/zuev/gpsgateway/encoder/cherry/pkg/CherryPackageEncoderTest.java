package com.zuev.gpsgateway.encoder.cherry.pkg;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

public final class CherryPackageEncoderTest {
    private final TestCherryPackageEncoder encoder = new TestCherryPackageEncoder();

    @Test
    public void packageShouldBeEncodedToString() {
        TestPackage givenPackage = new TestPackage("test message");

        String actual = encoder.encodeToString(givenPackage);
        String expected = "@ATEST@test message\0";
        assertEquals(expected, actual);
    }

    private record TestPackage(String message) {
    }

    private static final class TestCherryPackageEncoder extends CherryPackageEncoder<TestPackage> {
        private static final String PREFIX = "@ATEST@";

        public TestCherryPackageEncoder() {
            super(TestPackage.class, PREFIX);
        }

        @Override
        protected String encodePayload(TestPackage pkg) {
            return pkg.message();
        }
    }
}
