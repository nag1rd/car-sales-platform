package ru.nagirniy.api.dto.request;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CarFilterRequestDto {
    private Integer minPrice;
    private Integer maxPrice;
    private String brand;
    private String model;
    private String bodyType;
    private String fuelType;
    private Double minEnginePower;
    private Double maxEnginePower;
    private Double minEngineVolume;
    private Double maxEngineVolume;
    private String gearboxType;
    private String driveType;
    private String color;
}
