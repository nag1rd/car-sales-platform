package ru.nagirniy.infrastructure.repository;

import ru.nagirniy.domain.entity.orders.CustomOrder;
import ru.nagirniy.domain.exceptions.DomainValidationException;
import ru.nagirniy.domain.exceptions.EntityNotFoundException;
import ru.nagirniy.domain.repository.CustomOrderRepository;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.UUID;

public class InMemoryCustomOrderRepository implements CustomOrderRepository {
    private final HashMap<UUID, CustomOrder> orders = new HashMap<>();


    @Override
    public void save(CustomOrder order) {
        if (order == null) {
            throw new DomainValidationException("order can't be null");
        }
        orders.put(order.getId(), order);
    }

    @Override
    public CustomOrder findById(UUID id) {
        CustomOrder order = orders.get(id);
        if (order == null) {
            throw new EntityNotFoundException("no custom order for id: " + id);
        }
        return order;
    }

    @Override
    public List<CustomOrder> findAll() {
        return new ArrayList<>(orders.values());
    }

    @Override
    public void deleteById(UUID id) {
        if (!orders.containsKey(id)) {
            throw new EntityNotFoundException("no custom order for id: " + id);
        }
        orders.remove(id);
    }
}
