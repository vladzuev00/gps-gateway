package com.zuev.gpsgateway.client.login;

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
    private static final Map<String, TrackerAndPassword> TRACKERS_AND_PASSWORDS_BY_IMEIS = Map.of(
            "000000000000001", new TrackerAndPassword(new Tracker(1L, "000000000000001"), null),
            "000000000000002", new TrackerAndPassword(new Tracker(2L, "000000000000002"), "pass")
    );

    @Override
    public CompletableFuture<TrackerLoginResult> loginAsync(String imei, String password) {
        TrackerAndPassword trackerAndPassword = TRACKERS_AND_PASSWORDS_BY_IMEIS.get(imei);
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
