package ru.nagirniy.storage;

import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import io.grpc.Status;
import io.grpc.StatusRuntimeException;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import ru.nagirniy.grpc.cars.AvailableCarMessage;
import ru.nagirniy.grpc.cars.AvailableCarsServiceGrpc;
import ru.nagirniy.grpc.cars.GetAvailableCarByIdRequest;
import ru.nagirniy.grpc.cars.GetAvailableCarsRequest;
import ru.nagirniy.storage.persistence.entity.StoredCarEntity;
import ru.nagirniy.storage.persistence.repository.StoredCarJpaRepository;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest(properties = "grpc.server.port=19092")
@Testcontainers
class AvailableCarsGrpcServiceIT {

    private static ManagedChannel channel;
    private static AvailableCarsServiceGrpc.AvailableCarsServiceBlockingStub stub;

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine")
            .withDatabaseName("test_db")
            .withUsername("test")
            .withPassword("test");

    @Autowired
    private StoredCarJpaRepository storedCarJpaRepository;

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
        registry.add("spring.datasource.driver-class-name", postgres::getDriverClassName);
    }

    @BeforeAll
    static void createStub() {
        channel = ManagedChannelBuilder.forAddress("localhost", 19092)
                .usePlaintext()
                .build();
        stub = AvailableCarsServiceGrpc.newBlockingStub(channel);
    }

    @AfterAll
    static void shutdownStub() {
        if (channel != null) {
            channel.shutdownNow();
        }
    }

    @BeforeEach
    void resetCars() {
        StoredCarEntity bmw = storedCarJpaRepository.findById(UUID.fromString("33333333-3333-3333-3333-333333333333")).orElseThrow();
        bmw.setAvailable(true);
        storedCarJpaRepository.save(bmw);

        StoredCarEntity audi = storedCarJpaRepository.findById(UUID.fromString("44444444-4444-4444-4444-444444444444")).orElseThrow();
        audi.setAvailable(true);
        storedCarJpaRepository.save(audi);
    }

    @Test
    void shouldReturnOnlyAvailableCars() {
        StoredCarEntity audi = storedCarJpaRepository.findById(UUID.fromString("44444444-4444-4444-4444-444444444444")).orElseThrow();
        audi.setAvailable(false);
        storedCarJpaRepository.save(audi);

        var response = stub.getAvailableCars(GetAvailableCarsRequest.newBuilder().build());

        assertEquals(1, response.getCarsCount());
        assertEquals("BMW", response.getCars(0).getBrand());
    }

    @Test
    void shouldReturnCarById() {
        AvailableCarMessage car = stub.getAvailableCarById(
                GetAvailableCarByIdRequest.newBuilder()
                        .setId("33333333-3333-3333-3333-333333333333")
                        .build()
        );

        assertEquals("BMW", car.getBrand());
        assertEquals("Available", car.getStatus());
    }

    @Test
    void shouldReturnNotFoundForMissingCar() {
        StatusRuntimeException exception = Assertions.assertThrows(
                StatusRuntimeException.class,
                () -> stub.getAvailableCarById(
                        GetAvailableCarByIdRequest.newBuilder()
                                .setId("aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa")
                                .build()
                )
        );

        assertEquals(Status.Code.NOT_FOUND, exception.getStatus().getCode());
    }

    @Test
    void shouldReturnEmptyListWhenNoCarsAvailable() {
        storedCarJpaRepository.findAll().forEach(car -> {
            car.setAvailable(false);
            storedCarJpaRepository.save(car);
        });

        var response = stub.getAvailableCars(GetAvailableCarsRequest.newBuilder().build());

        assertEquals(0, response.getCarsCount());
    }
}
