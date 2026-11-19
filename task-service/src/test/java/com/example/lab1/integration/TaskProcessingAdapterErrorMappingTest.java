package com.example.lab1.integration;

import com.example.contracts.taskprocessing.v1.TaskIdRequest;
import com.example.contracts.taskprocessing.v1.TaskProcessingServiceGrpc;
import com.example.lab1.integration.config.GrpcClientProperties;
import com.example.lab1.integration.exception.SchedulerServiceUnavailableException;
import com.example.lab1.integration.exception.TaskProcessingNotFoundException;
import com.example.lab1.integration.grpc.GrpcTaskProcessingAdapter;
import com.example.lab1.integration.http.HttpTaskProcessingAdapter;
import com.example.lab1.integration.http.SchedulerHttpClient;
import io.grpc.Status;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class TaskProcessingAdapterErrorMappingTest {

    @Test
    void http404MapsToNotFoundException() {
        SchedulerHttpClient client = mock(SchedulerHttpClient.class);

        HttpClientErrorException exception =
                HttpClientErrorException.create(
                        HttpStatus.NOT_FOUND,
                        "Not Found",
                        HttpHeaders.EMPTY,
                        new byte[0],
                        StandardCharsets.UTF_8
                );

        when(client.getProcessingStatus(999L))
                .thenThrow(exception);

        HttpTaskProcessingAdapter adapter =
                new HttpTaskProcessingAdapter(client);

        assertThrows(
                TaskProcessingNotFoundException.class,
                () -> adapter.getProcessingStatus(999L)
        );
    }

    @Test
    void httpConnectionFailureMapsToUnavailableException() {
        SchedulerHttpClient client = mock(SchedulerHttpClient.class);

        when(client.getProcessingStatus(14L))
                .thenThrow(
                        new ResourceAccessException("Connection refused")
                );

        HttpTaskProcessingAdapter adapter =
                new HttpTaskProcessingAdapter(client);

        assertThrows(
                SchedulerServiceUnavailableException.class,
                () -> adapter.getProcessingStatus(14L)
        );
    }

    @Test
    void grpcNotFoundMapsToNotFoundException() {
        TaskProcessingServiceGrpc.TaskProcessingServiceBlockingStub stub =
                mock(
                        TaskProcessingServiceGrpc
                                .TaskProcessingServiceBlockingStub.class
                );

        GrpcClientProperties properties = properties();

        when(stub.withDeadlineAfter(
                3000,
                TimeUnit.MILLISECONDS
        )).thenReturn(stub);

        when(stub.getProcessingStatus(any(TaskIdRequest.class)))
                .thenThrow(
                        Status.NOT_FOUND
                                .withDescription("Not found")
                                .asRuntimeException()
                );

        GrpcTaskProcessingAdapter adapter =
                new GrpcTaskProcessingAdapter(stub, properties);

        assertThrows(
                TaskProcessingNotFoundException.class,
                () -> adapter.getProcessingStatus(999L)
        );
    }

    @Test
    void grpcDeadlineExceededMapsToUnavailableException() {
        TaskProcessingServiceGrpc.TaskProcessingServiceBlockingStub stub =
                mock(
                        TaskProcessingServiceGrpc
                                .TaskProcessingServiceBlockingStub.class
                );

        GrpcClientProperties properties = properties();

        when(stub.withDeadlineAfter(
                3000,
                TimeUnit.MILLISECONDS
        )).thenReturn(stub);

        when(stub.getProcessingStatus(any(TaskIdRequest.class)))
                .thenThrow(
                        Status.DEADLINE_EXCEEDED
                                .asRuntimeException()
                );

        GrpcTaskProcessingAdapter adapter =
                new GrpcTaskProcessingAdapter(stub, properties);

        assertThrows(
                SchedulerServiceUnavailableException.class,
                () -> adapter.getProcessingStatus(14L)
        );

        verify(stub).withDeadlineAfter(
                3000,
                TimeUnit.MILLISECONDS
        );
    }

    private GrpcClientProperties properties() {
        GrpcClientProperties properties =
                new GrpcClientProperties();

        properties.setDeadline(Duration.ofSeconds(3));

        return properties;
    }
}