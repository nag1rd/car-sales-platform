package ru.nagirniy.domain.entity.cars;

import ru.nagirniy.domain.entity.valueObjects.ComponentType;
import ru.nagirniy.domain.exceptions.DomainValidationException;

import java.util.List;
import java.util.UUID;

public class ComponentOption {

    private final UUID id;
    private final ComponentType type;
    private final String name;
    private final double price;

    private final List<UUID> compatibleModels;

    public ComponentOption(UUID id, ComponentType type, String name, double price, List<UUID> compatibleModels){
        if (id == null) throw new DomainValidationException("id can't be null");
        if (type == null) throw new DomainValidationException("type can't be null");

        this.id = id;
        this.type = type;
        this.name = name;
        this.price = price;
        this.compatibleModels = compatibleModels;
    }

    public UUID getId(){
        return this.id;
    }

    public ComponentType getType(){
        return this.type;
    }

    public boolean isCompatible(UUID modelId){
        return compatibleModels.contains(modelId);
    }

    public double getPrice(){
        return this.price;
    }

}
