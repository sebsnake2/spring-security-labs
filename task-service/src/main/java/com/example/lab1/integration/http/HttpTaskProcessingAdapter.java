package com.example.lab1.integration.http;

import com.example.lab1.integration.exception.SchedulerServiceUnavailableException;
import com.example.lab1.integration.exception.TaskProcessingNotFoundException;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClientResponseException;
import com.example.lab1.integration.port.TaskProcessingPort;
import org.springframework.beans.factory.annotation.Qualifier;

import java.time.Instant;
import java.util.function.Supplier;

@Component
@Qualifier("rawTaskProcessingPort")
@ConditionalOnProperty(
        prefix = "integration.scheduler",
        name = "transport",
        havingValue = "http",
        matchIfMissing = true
)
public class HttpTaskProcessingAdapter implements TaskProcessingPort {

    private final SchedulerHttpClient client;

    public HttpTaskProcessingAdapter(SchedulerHttpClient client) {
        this.client = client;
    }

    @Override
    public String getProcessingStatus(Long taskId) {
        return execute(taskId, () -> client.getProcessingStatus(taskId));
    }

    @Override
    public Instant getLastProcessedAt(Long taskId) {
        return execute(taskId, () -> client.getLastProcessedAt(taskId));
    }

    @Override
    public long getEventCount(Long taskId) {
        return execute(taskId, () -> client.getEventCount(taskId));
    }

    private <T> T execute(Long taskId, Supplier<T> call) {
        try {
            return call.get();
        } catch (HttpClientErrorException.NotFound ex) {
            throw new TaskProcessingNotFoundException(taskId, ex);
        } catch (ResourceAccessException | HttpServerErrorException ex) {
            throw new SchedulerServiceUnavailableException(
                    "Scheduler service is unavailable",
                    ex
            );
        } catch (RestClientResponseException ex) {
            throw new SchedulerServiceUnavailableException(
                    "Scheduler service returned status " + ex.getStatusCode(),
                    ex
            );
        }
    }
}