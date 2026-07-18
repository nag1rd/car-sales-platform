package ru.nagirniy;

import org.junit.jupiter.api.Test;
import ru.nagirniy.domain.entity.orders.StockOrder;
import ru.nagirniy.domain.exceptions.EntityNotFoundException;
import ru.nagirniy.infrastructure.repository.InMemoryStockOrderRepository;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

public class InMemoryStockOrderRepositoryTest {

    private StockOrder createOrder(){
        return new StockOrder(UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID());
    }

    @Test
    void saveAndFindByIdTest() {
        InMemoryStockOrderRepository repo = new InMemoryStockOrderRepository();
        StockOrder order = createOrder();

        repo.save(order);

        StockOrder found = repo.findById(order.getId());
        assertEquals(order.getId(), found.getId());
    }

    @Test
    void deleteByIdTest() {
        InMemoryStockOrderRepository repo = new InMemoryStockOrderRepository();
        StockOrder order = createOrder();

        repo.save(order);
        repo.deleteById(order.getId());

        assertThrows(EntityNotFoundException.class, () -> repo.findById(order.getId()));
    }

    @Test
    void findAllTest() {
        InMemoryStockOrderRepository repo = new InMemoryStockOrderRepository();
        repo.save(createOrder());
        repo.save(createOrder());

        List<StockOrder> all = repo.findAll();
        assertEquals(2, all.size());
    }

}
