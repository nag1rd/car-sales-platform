package ru.nagirniy;

import io.grpc.Server;
import io.grpc.ServerBuilder;
import io.grpc.stub.StreamObserver;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import ru.nagirniy.grpc.cars.AvailableCarsServiceGrpc;
import ru.nagirniy.grpc.cars.GetAvailableCarsRequest;
import ru.nagirniy.grpc.cars.GetAvailableCarsResponse;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
class CarControllerTimeoutIT {

    private static final int GRPC_PORT = 19091;
    private static Server grpcServer;

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine")
            .withDatabaseName("test_db")
            .withUsername("test")
            .withPassword("test");

    @BeforeAll
    static void startGrpcServer() throws Exception {
        grpcServer = ServerBuilder.forPort(GRPC_PORT)
                .addService(new AvailableCarsServiceGrpc.AvailableCarsServiceImplBase() {
                    @Override
                    public void getAvailableCars(GetAvailableCarsRequest request, StreamObserver<GetAvailableCarsResponse> responseObserver) {
                        try {
                            Thread.sleep(500);
                        } catch (InterruptedException exception) {
                            Thread.currentThread().interrupt();
                        }
                        responseObserver.onNext(GetAvailableCarsResponse.newBuilder().build());
                        responseObserver.onCompleted();
                    }
                })
                .build()
                .start();
    }

    @AfterAll
    static void stopGrpcServer() {
        if (grpcServer != null) {
            grpcServer.shutdownNow();
        }
    }

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
        registry.add("spring.datasource.driver-class-name", postgres::getDriverClassName);
        registry.add("grpc.client.storage.host", () -> "localhost");
        registry.add("grpc.client.storage.port", () -> GRPC_PORT);
        registry.add("grpc.client.storage.timeout", () -> "100ms");
    }

    @Autowired
    private MockMvc mockMvc;

    @Test
    void shouldReturnServiceUnavailableOnGrpcTimeout() throws Exception {
        mockMvc.perform(get("/api/v1/cars")
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_MANAGER"))))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.message").value("StorageService is unavailable"));
    }
}
