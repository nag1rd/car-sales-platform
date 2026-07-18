package ru.nagirniy.storage.grpc;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "grpc.server")
public class GrpcServerProperties {

    private int port = 9090;

    public int getPort() {
        return port;
    }

    public void setPort(int port) {
        this.port = port;
    }
}
