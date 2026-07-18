package ru.nagirniy.grpc;

import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import ru.nagirniy.grpc.cars.AvailableCarsServiceGrpc;

@Configuration
public class GrpcClientConfig {

    @Bean(destroyMethod = "shutdownNow")
    public ManagedChannel storageCarsChannel(GrpcStorageClientProperties properties) {
        return ManagedChannelBuilder.forAddress(properties.getHost(), properties.getPort())
                .usePlaintext()
                .build();
    }

    @Bean
    public AvailableCarsServiceGrpc.AvailableCarsServiceBlockingStub availableCarsBlockingStub(ManagedChannel storageCarsChannel) {
        return AvailableCarsServiceGrpc.newBlockingStub(storageCarsChannel);
    }
}
