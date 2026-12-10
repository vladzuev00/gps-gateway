package com.zuev.gpsgateway.config;

import com.zuev.gpsgateway.model.Message;
import jakarta.annotation.PostConstruct;
import org.apache.avro.util.ClassSecurityValidator;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AvroConfig {

    @PostConstruct
    public void registerTrustedClasses() {
        ClassSecurityValidator.setGlobal(
                ClassSecurityValidator.composite(
                        ClassSecurityValidator.getGlobal(),
                        ClassSecurityValidator.builder().add(Message.class).build()
                )
        );
    }
}
