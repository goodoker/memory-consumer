package com.example.memoryconsumer.config;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class MetricsConfig {

    @Bean
    public Counter customEndpointCounter(MeterRegistry registry) {
        return Counter.builder("custom.endpoint.calls")
                .description("Number of calls to custom endpoints")
                .register(registry);
    }
}