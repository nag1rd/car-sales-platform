package ru.nagirniy.persistence.entity;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import ru.nagirniy.domain.entity.valueObjects.ComponentType;

import java.util.List;

@Getter
@Setter
@Entity
@Table(name = "car_models")
public class CarModelEntity extends BaseEntity {

    @Column(name = "brand", nullable = false)
    private String brand;

    @Column(name = "model", nullable = false)
    private String model;

    @Column(name = "price", nullable = false)
    private double price;

    @ElementCollection
    @CollectionTable(name = "car_model_component_types", joinColumns = @JoinColumn(name = "car_model_id"))
    @Enumerated(EnumType.STRING)
    @Column(name = "component_type", nullable = false)
    private List<ComponentType> types;
}
