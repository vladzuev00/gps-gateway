package com.zuev.gpsgateway.validator.base;

import com.zuev.gpsgateway.validator.command.base.CommandValidator;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public final class CommandValidatorTest {
    private final TestCommandValidator validator = new TestCommandValidator();

    @Test
    public void validatorShouldBeAbleToValidatePackage() {
        Object givenPackage = new TestPackage();

        assertTrue(validator.isAbleValidate(givenPackage));
    }

    @Test
    public void validatorShouldNotBeAbleToValidatePackage() {
        Object givenPackage = new Object();

        assertFalse(validator.isAbleValidate(givenPackage));
    }

    @Test
    public void validatorShouldValidatePackage() {
        Object givenPackage = new TestPackage();

        validator.validate(givenPackage);
        assertSame(givenPackage, validator.validatedPackage);
    }

    private record TestPackage() {
    }

    private static final class TestCommandValidator extends CommandValidator<TestPackage> {
        private TestPackage validatedPackage;

        private TestCommandValidator() {
            super(TestPackage.class);
        }

        @Override
        protected void validateInternal(TestPackage pkg) {
            validatedPackage = pkg;
        }
    }
}
