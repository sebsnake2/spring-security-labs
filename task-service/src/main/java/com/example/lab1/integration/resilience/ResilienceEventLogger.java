package com.example.lab1.integration.resilience;

import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import io.github.resilience4j.retry.RetryRegistry;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class ResilienceEventLogger {

    private static final Logger log =
            LoggerFactory.getLogger(ResilienceEventLogger.class);

    private static final String BACKEND = "schedulerService";

    private final RetryRegistry retryRegistry;
    private final CircuitBreakerRegistry circuitBreakerRegistry;

    public ResilienceEventLogger(
            RetryRegistry retryRegistry,
            CircuitBreakerRegistry circuitBreakerRegistry
    ) {
        this.retryRegistry = retryRegistry;
        this.circuitBreakerRegistry = circuitBreakerRegistry;
    }

    @PostConstruct
    void registerListeners() {
        retryRegistry.retry(BACKEND)
                .getEventPublisher()
                .onRetry(event ->
                        log.warn(
                                "Retry attempt {} for {}: {}",
                                event.getNumberOfRetryAttempts(),
                                BACKEND,
                                event.getLastThrowable() == null
                                        ? "unknown"
                                        : event.getLastThrowable().getMessage()
                        )
                );

        circuitBreakerRegistry.circuitBreaker(BACKEND)
                .getEventPublisher()
                .onStateTransition(event ->
                        log.warn(
                                "Circuit breaker {} transition: {}",
                                BACKEND,
                                event.getStateTransition()
                        )
                );
    }
}