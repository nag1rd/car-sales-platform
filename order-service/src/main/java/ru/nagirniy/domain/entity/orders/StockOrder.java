package ru.nagirniy.domain.entity.orders;

import ru.nagirniy.domain.entity.valueObjects.OrderStatus;
import ru.nagirniy.domain.exceptions.DomainValidationException;

import java.util.UUID;

public class StockOrder {
    private final UUID id;
    private final UUID clientId;
    private final UUID managerId;
    private final UUID carId;

    private OrderStatus status = OrderStatus.Issued;

    public  StockOrder(UUID id, UUID clientId, UUID managerId, UUID carId) {
        if (id == null) throw new DomainValidationException("id can't be null");
        if (clientId == null) throw new DomainValidationException("clientId can't be null");
        if (managerId == null) throw new DomainValidationException("managerId can't be null");
        if (carId == null) throw new DomainValidationException("carId can't be null");

        this.id = id;
        this.clientId = clientId;
        this.managerId = managerId;
        this.carId = carId;
    }

    public void approveByManager(){
        checkCorrectStatus(OrderStatus.Issued);
        status = OrderStatus.ManagerApproved;
    }

    public void waitPayment(){
        checkCorrectStatus(OrderStatus.ManagerApproved);
        status = OrderStatus.WaitingPayment;
    }

    public void markPaid(){
        checkCorrectStatus(OrderStatus.WaitingPayment);
        status = OrderStatus.Paid;
    }

    public void markReadyForDelivery(){
        checkCorrectStatus(OrderStatus.Paid);
        status = OrderStatus.ReadyForDelivery;
    }

    public void complete(){
        checkCorrectStatus(OrderStatus.ReadyForDelivery);
        status = OrderStatus.Completed;
    }

    public void cancel(){
        if (status == OrderStatus.Issued || status == OrderStatus.ManagerApproved || status == OrderStatus.WaitingPayment){
            status = OrderStatus.Canceled;
            return;
        }
        throw new DomainValidationException("Order can't be canceled");
    }

    public UUID getId(){
        return this.id;
    }

    public UUID getClientId(){
        return this.clientId;
    }

    public UUID getManagerId(){
        return this.managerId;
    }

    public UUID getCarId(){
        return this.carId;
    }

    public OrderStatus getStatus(){
        return this.status;
    }

    private void checkCorrectStatus(OrderStatus correctStatus) {
        if (status != correctStatus){
            throw new DomainValidationException("Invalid status");
        }
    }
}
