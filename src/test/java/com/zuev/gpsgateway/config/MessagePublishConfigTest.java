package com.zuev.gpsgateway.config;

import com.zuev.gpsgateway.base.AbstractSpringBootTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;

import java.util.concurrent.ExecutorService;

import static org.junit.jupiter.api.Assertions.assertNotNull;

public final class MessagePublishConfigTest extends AbstractSpringBootTest {

    @Autowired
    @Qualifier("messagePublishExecutorService")
    private ExecutorService messagePublishExecutorService;

    @Test
    public void messagePublishExecutorServiceShouldBeCreated() {
        assertNotNull(messagePublishExecutorService);
    }
}
