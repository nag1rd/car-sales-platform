package ru.nagirniy.domain.entity.cars;

import ru.nagirniy.domain.entity.valueObjects.CarAvailability;
import ru.nagirniy.domain.exceptions.DomainValidationException;

import java.util.UUID;

public class Car {

    private final UUID id;

    private final String brand;

    private final String model;

    private CarAvailability status = CarAvailability.Available;

    private final String bodyType;

    private final String fuelType;

    private final double enginePower;

    private final double engineVolume;

    private final String gearboxType;

    private final String driveType;

    private final String color;

    private final int price;

    public Car(UUID id, String brand, String model, int price
    ,String bodyType, String fuelType, double enginePower, double engineVolume, String gearboxType
    ,String driveType, String color){
        this.id = id;
        this.brand = brand;
        this.model = model;
        this.price = price;
        this.bodyType = bodyType;
        this.fuelType = fuelType;
        this.enginePower = enginePower;
        this.engineVolume = engineVolume;
        this.gearboxType = gearboxType;
        this.driveType = driveType;
        this.color = color;

        if (id == null || brand.isBlank() || model.isBlank() || price <= 0 || bodyType.isBlank() || fuelType.isBlank()
        || enginePower <= 0 || engineVolume <= 0 || gearboxType.isBlank() || driveType.isBlank() || color.isBlank()){
            throw new DomainValidationException("Need more info about parameters");
        }
    }

    public boolean isAvailable(){
        return status.isAvailable();
    }

    public void reserve(){
        if (status == CarAvailability.NotAvailable || status == CarAvailability.Sold){
            throw new DomainValidationException("Status not correct");
        }
        status = CarAvailability.NotAvailable;
    }


    public void markSold(){
        if (status == CarAvailability.NotAvailable){
            status = CarAvailability.Sold;
        } else {
            throw new DomainValidationException("Status not correct");
        }
    }

    public UUID getId(){
        return this.id;
    }

    public String getBrand(){
        return this.brand;
    }

    public String getModel() {
        return this.model;
    }

    public int getPrice() {
        return this.price;
    }

    public String getBodyType() {
        return this.bodyType;
    }

    public String getFuelType() {
        return this.fuelType;
    }

    public double getEnginePower() {
        return this.enginePower;
    }

    public double getEngineVolume() {
        return this.engineVolume;
    }

    public String getGearboxType() {
        return this.gearboxType;
    }

    public String getDriveType() {
        return this.driveType;
    }

    public String getColor() {
        return this.color;
    }

    public CarAvailability getStatus() {
        return this.status;
    }
}
