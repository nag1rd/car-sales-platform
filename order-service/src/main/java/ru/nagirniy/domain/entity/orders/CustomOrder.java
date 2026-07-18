package ru.nagirniy.domain.entity.orders;

import ru.nagirniy.domain.entity.cars.CarConfiguration;
import ru.nagirniy.domain.entity.valueObjects.OrderStatus;
import ru.nagirniy.domain.exceptions.DomainValidationException;

import java.util.UUID;

public class CustomOrder {

    private final UUID id;
    private final UUID clientId;
    private final UUID managerId;
    private final CarConfiguration carConfiguration;

    private OrderStatus status = OrderStatus.Issued;

    public CustomOrder(UUID id, UUID clientId, UUID managerId, CarConfiguration carConfiguration) {

        if (id == null) throw new DomainValidationException("id can't be null");
        if (clientId == null) throw new DomainValidationException("clientId can't be null");
        if (managerId == null) throw new DomainValidationException("managerId can't be null");
        if (carConfiguration == null) throw new DomainValidationException("carConfiguration can't be null");

        this.id = id;
        this.clientId = clientId;
        this.managerId = managerId;
        this.carConfiguration = carConfiguration;
    }

    public void approveByWarehouse() {
        checkCorrectStatus(OrderStatus.Issued);
        status = OrderStatus.WarehouseApproved;
    }

    public void waitPayment() {
        checkCorrectStatus(OrderStatus.WarehouseApproved);
        status = OrderStatus.WaitingPayment;
    }

    public void markPaid() {
        checkCorrectStatus(OrderStatus.WaitingPayment);
        status = OrderStatus.Paid;
    }

    public void waitDelivery() {
        checkCorrectStatus(OrderStatus.Paid);
        status = OrderStatus.WaitingDelivery;
    }

    public void markReadyForDelivery() {
        checkCorrectStatus(OrderStatus.WaitingDelivery);
        status = OrderStatus.ReadyForDelivery;
    }

    public void complete() {
        checkCorrectStatus(OrderStatus.ReadyForDelivery);
        status = OrderStatus.Completed;
    }

    public void cancel() {
        if (status == OrderStatus.Completed) {
            throw new DomainValidationException("Completed order can't be canceled");
        }
        status = OrderStatus.Canceled;
    }

    public UUID getId() {
        return id;
    }

    public UUID getClientId() {
        return clientId;
    }

    public UUID getManagerId() {
        return managerId;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public CarConfiguration getConfiguration() {
        return carConfiguration;
    }

    private void checkCorrectStatus(OrderStatus correctStatus) {
        if (status != correctStatus) {
            throw new DomainValidationException("Invalid status transition");
        }
    }
}