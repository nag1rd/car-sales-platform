package ru.nagirniy.grpc;

import io.grpc.Status;
import io.grpc.StatusRuntimeException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import ru.nagirniy.api.dto.response.CarResponseDto;
import ru.nagirniy.grpc.cars.AvailableCarMessage;
import ru.nagirniy.grpc.cars.AvailableCarsServiceGrpc;
import ru.nagirniy.grpc.cars.GetAvailableCarByIdRequest;
import ru.nagirniy.grpc.cars.GetAvailableCarsRequest;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Slf4j
@Component
@RequiredArgsConstructor
public class StorageCarsGrpcClient {

    private final AvailableCarsServiceGrpc.AvailableCarsServiceBlockingStub blockingStub;
    private final AvailableCarGrpcMapper mapper;
    private final GrpcStorageClientProperties properties;

    public List<CarResponseDto> findAllAvailableCars() {
        try {
            log.info("Calling StorageService gRPC getAvailableCars");
            return blockingStub.withDeadlineAfter(properties.getTimeout().toMillis(), TimeUnit.MILLISECONDS)
                    .getAvailableCars(GetAvailableCarsRequest.newBuilder().build())
                    .getCarsList()
                    .stream()
                    .map(mapper::toDto)
                    .toList();
        } catch (StatusRuntimeException exception) {
            throw mapException(exception);
        }
    }

    public CarResponseDto findAvailableCarById(UUID id) {
        try {
            log.info("Calling StorageService gRPC getAvailableCarById {}", id);
            AvailableCarMessage message = blockingStub.withDeadlineAfter(properties.getTimeout().toMillis(), TimeUnit.MILLISECONDS)
                    .getAvailableCarById(GetAvailableCarByIdRequest.newBuilder().setId(id.toString()).build());
            return mapper.toDto(message);
        } catch (StatusRuntimeException exception) {
            throw mapException(exception);
        }
    }

    private RuntimeException mapException(StatusRuntimeException exception) {
        if (exception.getStatus().getCode() == Status.Code.NOT_FOUND) {
            return new NoSuchElementException("Resource not found");
        }

        return new StorageServiceUnavailableException("StorageService is unavailable", exception);
    }
}
