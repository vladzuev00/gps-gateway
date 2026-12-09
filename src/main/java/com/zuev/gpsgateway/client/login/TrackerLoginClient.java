package com.zuev.gpsgateway.client.login;

import com.zuev.gpsgateway.model.TrackerLoginResult;

import java.util.concurrent.CompletableFuture;

public interface TrackerLoginClient {
    CompletableFuture<TrackerLoginResult> loginAsync(String imei, String password);
}
