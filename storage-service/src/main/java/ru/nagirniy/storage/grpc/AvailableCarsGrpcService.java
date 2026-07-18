package ru.nagirniy.storage.grpc;

import io.grpc.Status;
import io.grpc.stub.StreamObserver;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import ru.nagirniy.grpc.cars.AvailableCarMessage;
import ru.nagirniy.grpc.cars.AvailableCarsServiceGrpc;
import ru.nagirniy.grpc.cars.GetAvailableCarByIdRequest;
import ru.nagirniy.grpc.cars.GetAvailableCarsRequest;
import ru.nagirniy.grpc.cars.GetAvailableCarsResponse;
import ru.nagirniy.storage.persistence.entity.StoredCarEntity;
import ru.nagirniy.storage.service.StoredCarQueryService;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
public class AvailableCarsGrpcService extends AvailableCarsServiceGrpc.AvailableCarsServiceImplBase {

    private final StoredCarQueryService storedCarQueryService;
    private final AvailableCarGrpcMapper mapper;

    @Override
    public void getAvailableCars(GetAvailableCarsRequest request, StreamObserver<GetAvailableCarsResponse> responseObserver) {
        List<AvailableCarMessage> cars = storedCarQueryService.findAllAvailable()
                .stream()
                .map(mapper::toMessage)
                .toList();

        log.info("gRPC getAvailableCars -> {} cars", cars.size());

        responseObserver.onNext(GetAvailableCarsResponse.newBuilder().addAllCars(cars).build());
        responseObserver.onCompleted();
    }

    @Override
    public void getAvailableCarById(GetAvailableCarByIdRequest request, StreamObserver<AvailableCarMessage> responseObserver) {
        try {
            StoredCarEntity car = storedCarQueryService.findAvailableById(UUID.fromString(request.getId()));
            log.info("gRPC getAvailableCarById -> {}", request.getId());
            responseObserver.onNext(mapper.toMessage(car));
            responseObserver.onCompleted();
        } catch (IllegalArgumentException | NoSuchElementException exception) {
            responseObserver.onError(
                    Status.NOT_FOUND
                            .withDescription("Available car not found")
                            .asRuntimeException()
            );
        }
    }
}
