package com.example.scheduler.grpc;

import com.example.contracts.taskprocessing.v1.EventCountResponse;
import com.example.contracts.taskprocessing.v1.LastProcessedAtResponse;
import com.example.contracts.taskprocessing.v1.ProcessingStatusResponse;
import com.example.contracts.taskprocessing.v1.TaskIdRequest;
import com.example.scheduler.service.TaskProcessingQueryService;
import io.grpc.Status;
import io.grpc.StatusRuntimeException;
import io.grpc.stub.StreamObserver;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class GrpcTaskProcessingServiceTest {

    @Mock
    private TaskProcessingQueryService queryService;

    private GrpcTaskProcessingService grpcService;

    @BeforeEach
    void setUp() {
        grpcService = new GrpcTaskProcessingService(queryService);
    }

    @Test
    @DisplayName("gRPC returns processing status")
    void returnsProcessingStatus() {
        when(queryService.getProcessingStatus(14L))
                .thenReturn(Optional.of("TODO"));

        @SuppressWarnings("unchecked")
        StreamObserver<ProcessingStatusResponse> observer =
                org.mockito.Mockito.mock(StreamObserver.class);

        grpcService.getProcessingStatus(request(14L), observer);

        ArgumentCaptor<ProcessingStatusResponse> captor =
                ArgumentCaptor.forClass(ProcessingStatusResponse.class);

        verify(observer).onNext(captor.capture());
        verify(observer).onCompleted();

        assertEquals("TODO", captor.getValue().getTaskStatus());
    }

    @Test
    @DisplayName("gRPC returns last processed timestamp")
    void returnsLastProcessedAt() {
        Instant instant = Instant.parse("2026-11-19T12:00:00Z");

        when(queryService.getLastProcessedAt(14L))
                .thenReturn(Optional.of(instant));

        @SuppressWarnings("unchecked")
        StreamObserver<LastProcessedAtResponse> observer =
                org.mockito.Mockito.mock(StreamObserver.class);

        grpcService.getLastProcessedAt(request(14L), observer);

        ArgumentCaptor<LastProcessedAtResponse> captor =
                ArgumentCaptor.forClass(LastProcessedAtResponse.class);

        verify(observer).onNext(captor.capture());
        verify(observer).onCompleted();

        assertEquals(
                instant.getEpochSecond(),
                captor.getValue().getProcessedAt().getSeconds()
        );
    }

    @Test
    @DisplayName("gRPC returns event count")
    void returnsEventCount() {
        when(queryService.getEventCount(14L)).thenReturn(3L);

        @SuppressWarnings("unchecked")
        StreamObserver<EventCountResponse> observer =
                org.mockito.Mockito.mock(StreamObserver.class);

        grpcService.getEventCount(request(14L), observer);

        ArgumentCaptor<EventCountResponse> captor =
                ArgumentCaptor.forClass(EventCountResponse.class);

        verify(observer).onNext(captor.capture());
        verify(observer).onCompleted();

        assertEquals(3L, captor.getValue().getCount());
    }

    @Test
    @DisplayName("Missing processing data returns gRPC NOT_FOUND")
    void missingTaskReturnsNotFound() {
        when(queryService.getProcessingStatus(999L))
                .thenReturn(Optional.empty());

        @SuppressWarnings("unchecked")
        StreamObserver<ProcessingStatusResponse> observer =
                org.mockito.Mockito.mock(StreamObserver.class);

        grpcService.getProcessingStatus(request(999L), observer);

        ArgumentCaptor<Throwable> captor =
                ArgumentCaptor.forClass(Throwable.class);

        verify(observer).onError(captor.capture());

        StatusRuntimeException exception =
                assertInstanceOf(
                        StatusRuntimeException.class,
                        captor.getValue()
                );

        assertEquals(
                Status.Code.NOT_FOUND,
                exception.getStatus().getCode()
        );
    }

    private TaskIdRequest request(long taskId) {
        return TaskIdRequest.newBuilder()
                .setTaskId(taskId)
                .build();
    }
}