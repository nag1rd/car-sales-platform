package ru.nagirniy.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import ru.nagirniy.domain.entity.valueObjects.CarAvailability;

@Getter
@Setter
@Entity
@Table(name = "cars")
public class CarEntity extends BaseEntity {

    @Column(name = "brand", nullable = false)
    private String brand;

    @Column(name = "model", nullable = false)
    private String model;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private CarAvailability status;

    @Column(name = "body_type", nullable = false)
    private String bodyType;

    @Column(name = "fuel_type", nullable = false)
    private String fuelType;

    @Column(name = "engine_power", nullable = false)
    private double enginePower;

    @Column(name = "engine_volume", nullable = false)
    private double engineVolume;

    @Column(name = "gearbox_type", nullable = false)
    private String gearboxType;

    @Column(name = "drive_type", nullable = false)
    private String driveType;

    @Column(name = "color", nullable = false)
    private String color;

    @Column(name = "price", nullable = false)
    private int price;
}
