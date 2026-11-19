package com.example.lab1.integration.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "integration.scheduler")
public class SchedulerIntegrationProperties {

    private Transport transport = Transport.HTTP;

    public Transport getTransport() {
        return transport;
    }

    public void setTransport(Transport transport) {
        this.transport = transport;
    }

    public enum Transport {
        HTTP,
        GRPC
    }
}