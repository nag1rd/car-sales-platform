package ru.nagirniy.domain.entity.orders;

import ru.nagirniy.domain.exceptions.DomainValidationException;

import java.time.LocalDateTime;
import java.util.UUID;

public class TestDriveRequest {
    private final UUID id;
    private final UUID clientId;
    private final UUID carId;
    private final LocalDateTime startAt;

    public TestDriveRequest(UUID id, UUID clientId, UUID carId, LocalDateTime startAt){
        if (id == null) throw new DomainValidationException("id can't be null");
        if (clientId == null) throw new DomainValidationException("clientId can't be null");
        if (carId == null) throw new DomainValidationException("carId can't be null");
        if (startAt == null) throw new DomainValidationException("startAt can't be null");

        this.id =id;
        this.clientId = clientId;
        this.carId = carId;
        this.startAt = startAt;
    }

    public UUID getId(){
        return this.id;
    }

    public UUID getClientId() {
        return this.clientId;
    }

    public UUID getCarId() {
        return this.carId;
    }

    public LocalDateTime getStartAt() {
        return this.startAt;
    }


}
