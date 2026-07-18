package ru.nagirniy.domain.repository;

import ru.nagirniy.domain.entity.orders.CustomOrder;

import java.util.List;
import java.util.UUID;

public interface CustomOrderRepository {
    void save(CustomOrder order);
    CustomOrder findById(UUID id);
    List<CustomOrder> findAll();
    void deleteById(UUID id);
}
