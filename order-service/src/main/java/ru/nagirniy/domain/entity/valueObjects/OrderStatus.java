package ru.nagirniy.domain.entity.valueObjects;

public enum OrderStatus {
    Issued,
    ManagerApproved,
    WaitingPayment,
    Paid,
    ReadyForDelivery,
    Completed,
    Canceled,
    WarehouseApproved,
    WaitingDelivery;

    public boolean isCompleted() {
        return this == Completed;
    }

    public boolean isCanceled() {
        return this == Canceled;
    }
}
