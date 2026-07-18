package ru.nagirniy.domain.entity.cars;

import ru.nagirniy.domain.entity.valueObjects.ComponentType;
import ru.nagirniy.domain.exceptions.DomainValidationException;

import java.util.List;
import java.util.UUID;

public class CarModel {
    private final UUID id;
    private final String  brand;
    private final String model;
    private final double price;

    private final List<ComponentType> types;

    public CarModel(UUID id, String brand, String model, double price, List<ComponentType> types){
        if (id == null) throw new DomainValidationException("id can't be null");
        if (brand == null || brand.isBlank()) throw new DomainValidationException("brand can't be null");
        if (model == null || model.isBlank()) throw new DomainValidationException("model can't be null");
        if (types == null || types.isEmpty()) throw new DomainValidationException("nodes can't be null");

        this.id = id;
        this.brand = brand;
        this.model = model;
        this.price = price;
        this.types = types;
    }

    public UUID getId() {
        return this.id;
    }

    public double getPrice(){
        return this.price;
    }

    public List<ComponentType> getTypes(){
        return this.types;
    }
}
