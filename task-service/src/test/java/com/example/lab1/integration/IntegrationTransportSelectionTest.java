package com.example.lab1.integration;

import com.example.contracts.taskprocessing.v1.TaskProcessingServiceGrpc;
import com.example.lab1.integration.config.GrpcClientProperties;
import com.example.lab1.integration.config.SchedulerIntegrationProperties;
import com.example.lab1.integration.grpc.GrpcTaskProcessingAdapter;
import com.example.lab1.integration.http.HttpTaskProcessingAdapter;
import com.example.lab1.integration.http.SchedulerHttpClient;
import com.example.lab1.integration.port.TaskProcessingStatusLookup;
import org.junit.jupiter.api.Test;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.context.annotation.Configuration;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;

class IntegrationTransportSelectionTest {

    private ApplicationContextRunner contextRunner() {
        return new ApplicationContextRunner()
                .withUserConfiguration(
                        TestConfig.class,
                        HttpTaskProcessingAdapter.class,
                        GrpcTaskProcessingAdapter.class
                )
                .withBean(
                        SchedulerHttpClient.class,
                        () -> mock(SchedulerHttpClient.class)
                )
                .withBean(
                        TaskProcessingServiceGrpc.TaskProcessingServiceBlockingStub.class,
                        () -> mock(
                                TaskProcessingServiceGrpc
                                        .TaskProcessingServiceBlockingStub.class
                        )
                );
    }

    @Test
    void httpTransportSelectsOnlyHttpAdapter() {
        contextRunner()
                .withPropertyValues(
                        "integration.scheduler.transport=http"
                )
                .run(context -> {
                    assertNull(context.getStartupFailure());

                    TaskProcessingStatusLookup adapter =
                            context.getBean(TaskProcessingStatusLookup.class);

                    assertInstanceOf(
                            HttpTaskProcessingAdapter.class,
                            adapter
                    );
                });
    }

    @Test
    void grpcTransportSelectsOnlyGrpcAdapter() {
        contextRunner()
                .withPropertyValues(
                        "integration.scheduler.transport=grpc"
                )
                .run(context -> {
                    assertNull(context.getStartupFailure());

                    TaskProcessingStatusLookup adapter =
                            context.getBean(TaskProcessingStatusLookup.class);

                    assertInstanceOf(
                            GrpcTaskProcessingAdapter.class,
                            adapter
                    );
                });
    }

    @Test
    void invalidTransportFailsStartup() {
        contextRunner()
                .withPropertyValues(
                        "integration.scheduler.transport=banana"
                )
                .run(context ->
                        assertNotNull(context.getStartupFailure())
                );
    }

    @Configuration(proxyBeanMethods = false)
    @EnableConfigurationProperties({
            SchedulerIntegrationProperties.class,
            GrpcClientProperties.class
    })
    static class TestConfig {
    }
}