package com.example.scheduler.config;

import com.example.scheduler.grpc.GrpcTaskProcessingService;
import io.grpc.Server;
import io.grpc.ServerBuilder;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.SmartLifecycle;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

@Component
@ConditionalOnProperty(
        prefix = "integration.grpc.server",
        name = "enabled",
        havingValue = "true"
)
public class GrpcServerLifecycle implements SmartLifecycle {

    private final GrpcServerProperties properties;
    private final GrpcTaskProcessingService grpcService;

    private Server server;
    private boolean running;

    public GrpcServerLifecycle(
            GrpcServerProperties properties,
            GrpcTaskProcessingService grpcService
    ) {
        this.properties = properties;
        this.grpcService = grpcService;
    }

    @Override
    public void start() {
        try {
            server = ServerBuilder
                    .forPort(properties.getPort())
                    .addService(grpcService)
                    .build()
                    .start();

            running = true;
        } catch (IOException ex) {
            throw new IllegalStateException(
                    "Failed to start gRPC server",
                    ex
            );
        }
    }

    @Override
    public void stop() {
        if (server != null) {
            server.shutdown();

            try {
                server.awaitTermination(5, TimeUnit.SECONDS);
            } catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
            }
        }

        running = false;
    }

    @Override
    public boolean isRunning() {
        return running;
    }

    @Override
    public boolean isAutoStartup() {
        return true;
    }
}