package ru.nagirniy.storage.persistence.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
@Entity
@Table(name = "part_stocks")
public class PartStockEntity {

    @Id
    private UUID id;

    private int quantity;
}
