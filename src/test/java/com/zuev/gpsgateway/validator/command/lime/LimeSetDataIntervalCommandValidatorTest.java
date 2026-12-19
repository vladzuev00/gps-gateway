package com.zuev.gpsgateway.validator.command.lime;

import com.zuev.gpsgateway.exception.lime.LimeInvalidCommandException;
import com.zuev.gpsgateway.model.lime.LimeSetDataIntervalCommand;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertThrows;

public final class LimeSetDataIntervalCommandValidatorTest {
    private final LimeSetDataIntervalCommandValidator validator = new LimeSetDataIntervalCommandValidator();

    @ParameterizedTest
    @ValueSource(ints = {1, 60, 65_535})
    public void packageShouldBeValidatedInternally(int givenSeconds) {
        LimeSetDataIntervalCommand givenPackage = new LimeSetDataIntervalCommand(givenSeconds);

        validator.validateInternal(givenPackage);
    }

    @ParameterizedTest
    @ValueSource(ints = {-1, 0, 65_536})
    public void packageShouldNotBeValidatedInternally(int givenSeconds) {
        LimeSetDataIntervalCommand givenPackage = new LimeSetDataIntervalCommand(givenSeconds);

        assertThrows(LimeInvalidCommandException.class, () -> validator.validateInternal(givenPackage));
    }
}
