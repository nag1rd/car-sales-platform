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
import java.util.UUID;

@Getter
@Setter
@Entity
@Table(name = "component_options")
public class ComponentOptionEntity extends BaseEntity {

    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false)
    private ComponentType type;

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "price", nullable = false)
    private double price;

    @ElementCollection
    @CollectionTable(name = "component_option_compatible_models", joinColumns = @JoinColumn(name = "component_option_id"))
    @Column(name = "car_model_id", nullable = false)
    private List<UUID> compatibleModels;
}
