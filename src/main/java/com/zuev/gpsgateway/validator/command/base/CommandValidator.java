package com.zuev.gpsgateway.validator.command.base;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public abstract class CommandValidator<PKG> {
    private final Class<PKG> packageType;

    public final boolean isAbleValidate(Object pkg) {
        return packageType.isInstance(pkg);
    }

    public final void validate(Object pkg) {
        PKG castedPackage = packageType.cast(pkg);
        validateInternal(castedPackage);
    }

    protected abstract void validateInternal(PKG pkg);
}
