package com.example.lab1.integration.resilience;

import com.example.lab1.integration.exception.SchedulerCircuitOpenException;
import com.example.lab1.integration.port.TaskProcessingPort;
import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
@Primary
public class ResilientTaskProcessingDecorator implements TaskProcessingPort {

    private static final String BACKEND = "schedulerService";

    private final TaskProcessingPort delegate;

    public ResilientTaskProcessingDecorator(
            @Qualifier("rawTaskProcessingPort")
            TaskProcessingPort delegate
    ) {
        this.delegate = delegate;
    }

    @Override
    @Retry(name = BACKEND)
    @CircuitBreaker(
            name = BACKEND,
            fallbackMethod = "statusCircuitOpenFallback"
    )
    public String getProcessingStatus(Long taskId) {
        return delegate.getProcessingStatus(taskId);
    }

    @Override
    @Retry(name = BACKEND)
    @CircuitBreaker(
            name = BACKEND,
            fallbackMethod = "lastProcessedCircuitOpenFallback"
    )
    public Instant getLastProcessedAt(Long taskId) {
        return delegate.getLastProcessedAt(taskId);
    }

    @Override
    @Retry(name = BACKEND)
    @CircuitBreaker(
            name = BACKEND,
            fallbackMethod = "eventCountCircuitOpenFallback"
    )
    public long getEventCount(Long taskId) {
        return delegate.getEventCount(taskId);
    }

    private String statusCircuitOpenFallback(
            Long taskId,
            CallNotPermittedException ex
    ) {
        throw circuitOpen(taskId, ex);
    }

    private Instant lastProcessedCircuitOpenFallback(
            Long taskId,
            CallNotPermittedException ex
    ) {
        throw circuitOpen(taskId, ex);
    }

    private long eventCountCircuitOpenFallback(
            Long taskId,
            CallNotPermittedException ex
    ) {
        throw circuitOpen(taskId, ex);
    }

    private SchedulerCircuitOpenException circuitOpen(
            Long taskId,
            CallNotPermittedException ex
    ) {
        return new SchedulerCircuitOpenException(
                "Scheduler service circuit breaker is open for task " + taskId,
                ex
        );
    }
}