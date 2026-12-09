package com.zuev.gpsgateway.client.login;

import com.zuev.gpsgateway.model.Tracker;
import com.zuev.gpsgateway.model.TrackerLoginResult;
import com.zuev.gpsgateway.model.TrackerLoginResult.Success;
import com.zuev.gpsgateway.model.TrackerLoginResult.UnknownImei;
import com.zuev.gpsgateway.model.TrackerLoginResult.WrongPassword;
import com.zuev.gpsgateway.properties.TrackerLoginStubProperties;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;

import static java.util.concurrent.CompletableFuture.completedFuture;
import static java.util.stream.Collectors.toUnmodifiableMap;

@Component
@ConditionalOnProperty(prefix = "tracker-login", name = "client", havingValue = "stub")
public final class StubTrackerLoginClient implements TrackerLoginClient {
    private final Map<String, StubTracker> stubTrackersByImeis;

    public StubTrackerLoginClient(TrackerLoginStubProperties properties) {
        stubTrackersByImeis = properties.trackers()
                .stream()
                .collect(toUnmodifiableMap(TrackerLoginStubProperties.Tracker::imei, this::createStubTracker));
    }

    @Override
    public CompletableFuture<TrackerLoginResult> loginAsync(String imei, String password) {
        StubTracker stubTracker = stubTrackersByImeis.get(imei);
        if (stubTracker == null) {
            return completedFuture(new UnknownImei());
        }
        if (!Objects.equals(stubTracker.password(), password)) {
            return completedFuture(new WrongPassword());
        }
        return completedFuture(new Success(stubTracker.tracker()));
    }

    private StubTracker createStubTracker(TrackerLoginStubProperties.Tracker tracker) {
        return new StubTracker(new Tracker(tracker.id(), tracker.imei()), tracker.password());
    }

    record StubTracker(Tracker tracker, String password) {
    }
}
