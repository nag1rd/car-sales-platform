package ru.nagirniy.domain.repository;

import ru.nagirniy.domain.entity.orders.StockOrder;

import java.util.List;
import java.util.UUID;

public interface StockOrderRepository {

    public void save(StockOrder order);

    public StockOrder findById(UUID id);

    public List<StockOrder> findAll();

    public void deleteById(UUID id);

}
