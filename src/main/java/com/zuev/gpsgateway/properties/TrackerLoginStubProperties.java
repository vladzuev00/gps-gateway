package com.zuev.gpsgateway.properties;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;

@ConfigurationProperties("tracker-login.stub")
@ConditionalOnProperty(prefix = "tracker-login", name = "client", havingValue = "stub")
public record TrackerLoginStubProperties(List<Tracker> trackers) {

    public record Tracker(long id, String imei, String password) {
    }
}
