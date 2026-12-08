package com.zuev.gpsgateway.client.login;

import com.zuev.gpsgateway.model.Tracker;
import com.zuev.gpsgateway.model.TrackerLoginResult;
import com.zuev.gpsgateway.model.TrackerLoginResult.Success;
import com.zuev.gpsgateway.model.TrackerLoginResult.UnknownImei;
import com.zuev.gpsgateway.model.TrackerLoginResult.WrongPassword;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;

public final class StubTrackerLoginClientTest {
    private final StubTrackerLoginClient client = new StubTrackerLoginClient();

    @ParameterizedTest
    @MethodSource("trackerShouldBeLoggedInAsyncMethodSource")
    public void trackerShouldBeLoggedInAsync(String givenImei, String givenPassword, TrackerLoginResult expected) {
        TrackerLoginResult actual = client.loginAsync(givenImei, givenPassword).join();
        assertEquals(expected, actual);
    }

    private static Stream<Arguments> trackerShouldBeLoggedInAsyncMethodSource() {
        return Stream.of(
                Arguments.of("000000000000001", null, new Success(new Tracker(1L, "000000000000001"))),
                Arguments.of("000000000000001", "pass", new WrongPassword()),
                Arguments.of("000000000000002", "pass", new Success(new Tracker(2L, "000000000000002"))),
                Arguments.of("000000000000002", null, new WrongPassword()),
                Arguments.of("000000000000002", "pass2", new WrongPassword()),
                Arguments.of("000000000000000", "pass", new UnknownImei())
        );
    }
}
