package ru.nagirniy.domain.entity.valueObjects;

public enum UserRole{
    Client,
    Manager,
    WarehouseAdmin,
    SystemAdmin;

    public boolean isClient(){
        return this == Client;
    }

    public boolean isManager(){
        return this == Manager;
    }
}