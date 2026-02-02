package com.example.siamch.infrastructure.config;


import com.example.siamch.application.observer.TelemetryEventBus;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class EventBusConfig {

    @Bean
    public TelemetryEventBus telemetryEventBus() {
        return TelemetryEventBus.getInstance();
    }
}
