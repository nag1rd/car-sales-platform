package ru.nagirniy.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import ru.nagirniy.domain.entity.valueObjects.ComponentType;

@Getter
@Setter
@Entity
@Table(name = "car_configuration_options")
public class CarConfigurationOptionEntity extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "car_configuration_id", nullable = false)
    private CarConfigurationEntity carConfiguration;

    @Enumerated(EnumType.STRING)
    @Column(name = "component_type", nullable = false)
    private ComponentType componentType;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "component_option_id", nullable = false)
    private ComponentOptionEntity componentOption;
}
