package com.example.scheduler.grpc;

import com.example.contracts.taskprocessing.v1.EventCountResponse;
import com.example.contracts.taskprocessing.v1.LastProcessedAtResponse;
import com.example.contracts.taskprocessing.v1.ProcessingStatusResponse;
import com.example.contracts.taskprocessing.v1.TaskIdRequest;
import com.example.contracts.taskprocessing.v1.TaskProcessingServiceGrpc;
import com.example.scheduler.service.TaskProcessingQueryService;
import com.google.protobuf.Timestamp;
import io.grpc.Status;
import io.grpc.stub.StreamObserver;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
public class GrpcTaskProcessingService
        extends TaskProcessingServiceGrpc.TaskProcessingServiceImplBase {

    private final TaskProcessingQueryService queryService;

    public GrpcTaskProcessingService(TaskProcessingQueryService queryService) {
        this.queryService = queryService;
    }

    @Override
    public void getProcessingStatus(
            TaskIdRequest request,
            StreamObserver<ProcessingStatusResponse> responseObserver
    ) {
        Long taskId = request.getTaskId();

        queryService.getProcessingStatus(taskId)
                .ifPresentOrElse(
                        status -> {
                            ProcessingStatusResponse response =
                                    ProcessingStatusResponse.newBuilder()
                                            .setTaskStatus(status)
                                            .setEventType("TASK_EVENT")
                                            .build();

                            responseObserver.onNext(response);
                            responseObserver.onCompleted();
                        },
                        () -> notFound(taskId, responseObserver)
                );
    }

    @Override
    public void getLastProcessedAt(
            TaskIdRequest request,
            StreamObserver<LastProcessedAtResponse> responseObserver
    ) {
        Long taskId = request.getTaskId();

        queryService.getLastProcessedAt(taskId)
                .ifPresentOrElse(
                        instant -> {
                            LastProcessedAtResponse response =
                                    LastProcessedAtResponse.newBuilder()
                                            .setProcessedAt(toTimestamp(instant))
                                            .build();

                            responseObserver.onNext(response);
                            responseObserver.onCompleted();
                        },
                        () -> notFound(taskId, responseObserver)
                );
    }

    @Override
    public void getEventCount(
            TaskIdRequest request,
            StreamObserver<EventCountResponse> responseObserver
    ) {
        Long taskId = request.getTaskId();
        long count = queryService.getEventCount(taskId);

        if (count == 0) {
            notFound(taskId, responseObserver);
            return;
        }

        EventCountResponse response =
                EventCountResponse.newBuilder()
                        .setCount(count)
                        .build();

        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }

    private Timestamp toTimestamp(Instant instant) {
        return Timestamp.newBuilder()
                .setSeconds(instant.getEpochSecond())
                .setNanos(instant.getNano())
                .build();
    }

    private <T> void notFound(
            Long taskId,
            StreamObserver<T> responseObserver
    ) {
        responseObserver.onError(
                Status.NOT_FOUND
                        .withDescription(
                                "Processing data not found for task " + taskId
                        )
                        .asRuntimeException()
        );
    }
}