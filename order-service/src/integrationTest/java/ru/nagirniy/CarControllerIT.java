package ru.nagirniy;

import io.grpc.Server;
import io.grpc.ServerBuilder;
import io.grpc.stub.StreamObserver;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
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
import ru.nagirniy.grpc.cars.AvailableCarMessage;
import ru.nagirniy.grpc.cars.AvailableCarsServiceGrpc;
import ru.nagirniy.grpc.cars.GetAvailableCarsRequest;
import ru.nagirniy.grpc.cars.GetAvailableCarsResponse;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;

@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
class CarControllerIT {

    private static final int GRPC_PORT = 19090;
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
                        responseObserver.onNext(GetAvailableCarsResponse.newBuilder()
                                .addCars(car("33333333-3333-3333-3333-333333333333", "BMW", "320i", "Black", 3000000))
                                .addCars(car("44444444-4444-4444-4444-444444444444", "Audi", "A4", "White", 3500000))
                                .build());
                        responseObserver.onCompleted();
                    }

                    @Override
                    public void getAvailableCarById(ru.nagirniy.grpc.cars.GetAvailableCarByIdRequest request, StreamObserver<AvailableCarMessage> responseObserver) {
                        if ("33333333-3333-3333-3333-333333333333".equals(request.getId())) {
                            responseObserver.onNext(car("33333333-3333-3333-3333-333333333333", "BMW", "320i", "Black", 3000000));
                            responseObserver.onCompleted();
                            return;
                        }

                        responseObserver.onError(io.grpc.Status.NOT_FOUND.asRuntimeException());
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
    }

    @Autowired
    private MockMvc mockMvc;

    @Test
    void shouldReturnAllCarsThroughGrpc() throws Exception {
        mockMvc.perform(get("/api/v1/cars")
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_USER"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].brand").value("BMW"))
                .andExpect(jsonPath("$[1].brand").value("Audi"));
    }

    @Test
    void shouldFilterCarsByBrand() throws Exception {
        mockMvc.perform(get("/api/v1/cars")
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_MANAGER")))
                        .param("brand", "BMW"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].brand").value("BMW"));
    }

    @Test
    void shouldReturnSingleCarById() throws Exception {
        mockMvc.perform(get("/api/v1/cars/33333333-3333-3333-3333-333333333333")
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_ADMIN"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.brand").value("BMW"))
                .andExpect(jsonPath("$.status").value("Available"));
    }

    @Test
    void shouldReturnNotFoundWhenCarMissing() throws Exception {
        mockMvc.perform(get("/api/v1/cars/aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa")
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_USER"))))
                .andExpect(status().isNotFound());
    }

    private static AvailableCarMessage car(String id, String brand, String model, String color, int price) {
        return AvailableCarMessage.newBuilder()
                .setId(id)
                .setBrand(brand)
                .setModel(model)
                .setStatus("Available")
                .setBodyType("Sedan")
                .setFuelType("Petrol")
                .setEnginePower(180)
                .setEngineVolume(2.0)
                .setGearboxType("Automatic")
                .setDriveType("Rear")
                .setColor(color)
                .setPrice(price)
                .build();
    }
}
