package com.zuev.gpsgateway.client;

import com.zuev.gpsgateway.model.Tracker;
import com.zuev.gpsgateway.model.TrackerLoginResult;
import com.zuev.gpsgateway.model.TrackerLoginResult.Success;
import com.zuev.gpsgateway.model.TrackerLoginResult.UnknownImei;
import com.zuev.gpsgateway.model.TrackerLoginResult.WrongPassword;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;

import static java.util.concurrent.CompletableFuture.completedFuture;

@Component
@ConditionalOnProperty(prefix = "tracker-login", name = "client", havingValue = "stub")
public final class StubTrackerLoginClient implements TrackerLoginClient {
    private static final Map<String, TrackerWithPassword> TRACKERS_WITH_PASSWORDS_BY_IMEIS = Map.of(
            "123456789012345", new TrackerWithPassword(new Tracker(1L, "123456789012345"), null),
            "987654321098765", new TrackerWithPassword(new Tracker(2L, "987654321098765"), "pass")
    );

    @Override
    public CompletableFuture<TrackerLoginResult> loginAsync(String imei, String password) {
        TrackerWithPassword trackerWithPassword = TRACKERS_WITH_PASSWORDS_BY_IMEIS.get(imei);
        if (trackerWithPassword == null) {
            return completedFuture(new UnknownImei());
        }
        if (!Objects.equals(trackerWithPassword.password(), password)) {
            return completedFuture(new WrongPassword());
        }
        return completedFuture(new Success(trackerWithPassword.tracker()));
    }

    private record TrackerWithPassword(Tracker tracker, String password) {
    }
}
