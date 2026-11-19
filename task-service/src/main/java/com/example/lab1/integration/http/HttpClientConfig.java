package com.example.lab1.integration.http;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.service.registry.ImportHttpServices;

@Configuration(proxyBeanMethods = false)
@ConditionalOnProperty(
        prefix = "integration.scheduler",
        name = "transport",
        havingValue = "http",
        matchIfMissing = true
)
@ImportHttpServices(
        group = "scheduler",
        types = SchedulerHttpClient.class
)
public class HttpClientConfig {
}