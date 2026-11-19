package com.example.lab1.integration.grpc;

import com.example.contracts.taskprocessing.v1.TaskProcessingServiceGrpc;
import com.example.lab1.integration.config.GrpcClientProperties;
import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConditionalOnProperty(
        prefix = "integration.scheduler",
        name = "transport",
        havingValue = "grpc"
)
public class GrpcClientConfig {

    @Bean(destroyMethod = "shutdown")
    public ManagedChannel schedulerGrpcChannel(
            GrpcClientProperties properties
    ) {
        return ManagedChannelBuilder
                .forAddress(
                        properties.getHost(),
                        properties.getPort()
                )
                .usePlaintext()
                .build();
    }

    @Bean
    public TaskProcessingServiceGrpc.TaskProcessingServiceBlockingStub
    taskProcessingBlockingStub(ManagedChannel schedulerGrpcChannel) {

        return TaskProcessingServiceGrpc
                .newBlockingStub(schedulerGrpcChannel);
    }
}