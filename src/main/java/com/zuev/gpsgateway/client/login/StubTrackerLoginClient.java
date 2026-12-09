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

//TODO refactor
@Component
@ConditionalOnProperty(prefix = "tracker-login", name = "client", havingValue = "stub")
public final class StubTrackerLoginClient implements TrackerLoginClient {
    private final Map<String, TrackerAndPassword> trackersAndPasswordsByImeis;

    public StubTrackerLoginClient(TrackerLoginStubProperties properties) {
        trackersAndPasswordsByImeis = properties.trackers().stream()
                .collect(toUnmodifiableMap(
                        TrackerLoginStubProperties.Tracker::imei,
                        tracker -> new TrackerAndPassword(new Tracker(tracker.id(), tracker.imei()), tracker.password())
                ));
    }

    @Override
    public CompletableFuture<TrackerLoginResult> loginAsync(String imei, String password) {
        TrackerAndPassword trackerAndPassword = trackersAndPasswordsByImeis.get(imei);
        if (trackerAndPassword == null) {
            return completedFuture(new UnknownImei());
        }
        if (!Objects.equals(trackerAndPassword.password(), password)) {
            return completedFuture(new WrongPassword());
        }
        return completedFuture(new Success(trackerAndPassword.tracker()));
    }

    private record TrackerAndPassword(Tracker tracker, String password) {
    }
}
