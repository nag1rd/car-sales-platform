package ru.nagirniy.storage.grpc;

import io.grpc.BindableService;
import io.grpc.Server;
import io.grpc.ServerBuilder;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.SmartLifecycle;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.List;

@Slf4j
@Component
public class GrpcServerLifecycle implements SmartLifecycle {

    private final GrpcServerProperties properties;
    private final List<BindableService> services;

    private Server server;
    private boolean running;

    public GrpcServerLifecycle(GrpcServerProperties properties, List<BindableService> services) {
        this.properties = properties;
        this.services = services;
    }

    @Override
    public void start() {
        if (running) {
            return;
        }

        try {
            ServerBuilder<?> builder = ServerBuilder.forPort(properties.getPort());
            services.forEach(builder::addService);
            server = builder.build().start();
            running = true;
            log.info("gRPC server started on port {}", properties.getPort());
        } catch (IOException exception) {
            throw new IllegalStateException("Failed to start gRPC server", exception);
        }
    }

    @Override
    public void stop() {
        if (server != null) {
            server.shutdown();
        }
        running = false;
    }

    @Override
    public boolean isRunning() {
        return running;
    }

    @Override
    public int getPhase() {
        return Integer.MAX_VALUE;
    }
}
