package ru.nagirniy.infrastructure.repository;

import ru.nagirniy.domain.entity.orders.StockOrder;
import ru.nagirniy.domain.exceptions.DomainValidationException;
import ru.nagirniy.domain.exceptions.EntityNotFoundException;
import ru.nagirniy.domain.repository.StockOrderRepository;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.UUID;

public class InMemoryStockOrderRepository implements StockOrderRepository {

    private HashMap<UUID, StockOrder> orders = new HashMap<>();

    @Override
    public void save(StockOrder order){
        if (order == null){
            throw new DomainValidationException("order can't be null");
        }
        orders.put(order.getId(), order);
    }

    @Override
    public StockOrder findById(UUID id) {
        StockOrder order = orders.get(id);
        if (order == null){
            throw new EntityNotFoundException("no order for id: " + id);
        }
        return order;
    }

    @Override
    public List<StockOrder> findAll() {
        return new ArrayList<>(orders.values());
    }

    @Override
    public void deleteById(UUID id) {
        if (!orders.containsKey(id)){
            throw new EntityNotFoundException("no order for id: " + id);
        }
        orders.remove(id);
    }
}
