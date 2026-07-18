package ru.nagirniy.domain.entity.valueObjects;

public enum CarAvailability {
    Available,
    NotAvailable,
    Sold;

    public boolean isAvailable() {
        return this == Available;
    }
}
