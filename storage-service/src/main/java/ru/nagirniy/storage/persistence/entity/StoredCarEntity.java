package ru.nagirniy.storage.persistence.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Column;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
@Entity
@Table(name = "stored_cars")
public class StoredCarEntity {

    @Id
    private UUID id;

    @Column(nullable = false)
    private String brand;

    @Column(nullable = false)
    private String model;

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

    @Column(nullable = false)
    private String color;

    @Column(nullable = false)
    private int price;

    private boolean available;
}
