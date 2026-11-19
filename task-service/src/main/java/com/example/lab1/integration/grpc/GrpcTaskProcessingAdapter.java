package com.example.lab1.integration.grpc;

import com.example.contracts.taskprocessing.v1.EventCountResponse;
import com.example.contracts.taskprocessing.v1.LastProcessedAtResponse;
import com.example.contracts.taskprocessing.v1.ProcessingStatusResponse;
import com.example.contracts.taskprocessing.v1.TaskIdRequest;
import com.example.contracts.taskprocessing.v1.TaskProcessingServiceGrpc;
import com.example.lab1.integration.config.GrpcClientProperties;
import com.example.lab1.integration.exception.SchedulerServiceUnavailableException;
import com.example.lab1.integration.exception.TaskProcessingNotFoundException;
import com.example.lab1.integration.port.TaskEventCountLookup;
import com.example.lab1.integration.port.TaskLastProcessedLookup;
import com.example.lab1.integration.port.TaskProcessingStatusLookup;
import io.grpc.Status;
import io.grpc.StatusRuntimeException;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;

@Component
@ConditionalOnProperty(
        prefix = "integration.scheduler",
        name = "transport",
        havingValue = "grpc"
)
public class GrpcTaskProcessingAdapter implements
        TaskProcessingStatusLookup,
        TaskLastProcessedLookup,
        TaskEventCountLookup {

    private final TaskProcessingServiceGrpc.TaskProcessingServiceBlockingStub stub;
    private final GrpcClientProperties properties;

    public GrpcTaskProcessingAdapter(
            TaskProcessingServiceGrpc.TaskProcessingServiceBlockingStub stub,
            GrpcClientProperties properties
    ) {
        this.stub = stub;
        this.properties = properties;
    }

    @Override
    public String getProcessingStatus(Long taskId) {
        ProcessingStatusResponse response = execute(
                taskId,
                () -> stubWithDeadline().getProcessingStatus(request(taskId))
        );

        return response.getTaskStatus();
    }

    @Override
    public Instant getLastProcessedAt(Long taskId) {
        LastProcessedAtResponse response = execute(
                taskId,
                () -> stubWithDeadline().getLastProcessedAt(request(taskId))
        );

        return Instant.ofEpochSecond(
                response.getProcessedAt().getSeconds(),
                response.getProcessedAt().getNanos()
        );
    }

    @Override
    public long getEventCount(Long taskId) {
        EventCountResponse response = execute(
                taskId,
                () -> stubWithDeadline().getEventCount(request(taskId))
        );

        return response.getCount();
    }

    private TaskIdRequest request(Long taskId) {
        return TaskIdRequest.newBuilder()
                .setTaskId(taskId)
                .build();
    }

    private TaskProcessingServiceGrpc.TaskProcessingServiceBlockingStub
    stubWithDeadline() {

        return stub.withDeadlineAfter(
                properties.getDeadline().toMillis(),
                TimeUnit.MILLISECONDS
        );
    }

    private <T> T execute(Long taskId, Supplier<T> call) {
        try {
            return call.get();
        } catch (StatusRuntimeException ex) {
            if (ex.getStatus().getCode() == Status.Code.NOT_FOUND) {
                throw new TaskProcessingNotFoundException(taskId, ex);
            }

            throw new SchedulerServiceUnavailableException(
                    "Scheduler service is unavailable: "
                            + ex.getStatus().getCode(),
                    ex
            );
        }
    }
}