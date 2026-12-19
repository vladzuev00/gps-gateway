package com.zuev.gpsgateway.validator.command.lime;

import com.zuev.gpsgateway.exception.lime.LimeInvalidCommandException;
import com.zuev.gpsgateway.model.lime.LimeSetDataIntervalCommand;
import com.zuev.gpsgateway.validator.command.base.CommandValidator;
import org.springframework.stereotype.Component;

@Component
public final class LimeSetDataIntervalCommandValidator extends CommandValidator<LimeSetDataIntervalCommand> {
    private static final int MIN_SECONDS = 1;
    private static final int MAX_SECONDS = 65_535;

    public LimeSetDataIntervalCommandValidator() {
        super(LimeSetDataIntervalCommand.class);
    }

    @Override
    protected void validateInternal(LimeSetDataIntervalCommand pkg) {
        if (pkg.seconds() < MIN_SECONDS || pkg.seconds() > MAX_SECONDS) {
            throw new LimeInvalidCommandException(
                    "Lime data interval must be from %d to %d seconds inclusive".formatted(MIN_SECONDS, MAX_SECONDS)
            );
        }
    }
}
