package ru.nagirniy.storage.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import ru.nagirniy.storage.domain.BuildOrderStatus;

import java.util.UUID;

@Getter
@Setter
@Entity
@Table(name = "build_orders")
public class BuildOrderEntity extends BaseEntity {

    @Column(nullable = false)
    private UUID sourceOrderId;

    @Column(nullable = false)
    private String sourceOrderType;

    private UUID carId;

    private UUID carModelId;

    @Column(columnDefinition = "TEXT")
    private String requiredComponentIds;

    private UUID warehouseAdminId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private BuildOrderStatus status;
}
