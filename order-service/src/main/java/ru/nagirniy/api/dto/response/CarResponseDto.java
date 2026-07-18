package ru.nagirniy.api.dto.response;

import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
public class CarResponseDto {
    private UUID id;
    private String brand;
    private String model;
    private String status;
    private String bodyType;
    private String fuelType;
    private double enginePower;
    private double engineVolume;
    private String gearboxType;
    private String driveType;
    private String color;
    private int price;
}
