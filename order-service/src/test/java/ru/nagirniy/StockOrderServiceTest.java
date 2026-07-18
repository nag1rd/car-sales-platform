package ru.nagirniy;

import org.junit.jupiter.api.Test;
import ru.nagirniy.appilcation.service.StockOrderService;
import ru.nagirniy.domain.entity.cars.Car;
import ru.nagirniy.domain.entity.orders.StockOrder;
import ru.nagirniy.domain.entity.users.User;
import ru.nagirniy.domain.entity.valueObjects.UserRole;
import ru.nagirniy.domain.exceptions.DomainValidationException;
import ru.nagirniy.infrastructure.repository.InMemoryCarRepository;
import ru.nagirniy.infrastructure.repository.InMemoryStockOrderRepository;
import ru.nagirniy.infrastructure.repository.InMemoryUserRepository;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

public class StockOrderServiceTest {

    private Car createCar() {
        return new Car(UUID.randomUUID(),
                "BMW",
                "320i",
                3500000,
                "sedan",
                "gasoline",
                184.0,
                2.0,
                "automatic",
                "rwd",
                "black"
        );
    }

    private User createClient(){
        return new User(UUID.randomUUID(), UserRole.Client);
    }

    private User createManager(){
        return new User(UUID.randomUUID(), UserRole.Manager);
    }

    @Test
    void createOrderTest(){
        User client = createClient();
        User manager = createManager();

        InMemoryCarRepository carRepository = new InMemoryCarRepository();
        InMemoryStockOrderRepository orderRepository = new InMemoryStockOrderRepository();
        InMemoryUserRepository userRepository = new InMemoryUserRepository();

        StockOrderService service = new StockOrderService(carRepository, orderRepository, userRepository);

        userRepository.save(client);
        userRepository.save(manager);

        Car car = createCar();
        carRepository.save(car);

        StockOrder order = service.createOrder(client.getId(), car.getId());

        assertEquals(client.getId(), order.getClientId());
        assertEquals(manager.getId(), order.getManagerId());
        assertEquals(car.getId(), order.getCarId());

        Car updateCar = carRepository.findById(car.getId());

        assertFalse(updateCar.isAvailable());
    }

    @Test
    void createOrderWithTwoManagerTest(){
        User client = createClient();
        User manager1 = createManager();
        User manager2 = createManager();

        InMemoryCarRepository carRepository = new InMemoryCarRepository();
        InMemoryStockOrderRepository orderRepository = new InMemoryStockOrderRepository();
        InMemoryUserRepository userRepository = new InMemoryUserRepository();

        StockOrderService service = new StockOrderService(carRepository, orderRepository, userRepository);

        userRepository.save(client);
        userRepository.save(manager1);
        userRepository.save(manager2);

        Car car1 = createCar();
        Car car2 = createCar();
        carRepository.save(car1);
        carRepository.save(car2);

        StockOrder order1 = service.createOrder(client.getId(), car1.getId());
        assertEquals(manager1.getId(), order1.getManagerId());

        StockOrder order2 = service.createOrder(client.getId(), car2.getId());
        assertEquals(manager2.getId(), order2.getManagerId());
    }

    @Test
    void createOrderFailifNoManagers() {
        User client = createClient();
        InMemoryCarRepository carRepository = new InMemoryCarRepository();
        InMemoryStockOrderRepository orderRepository = new InMemoryStockOrderRepository();
        InMemoryUserRepository userRepository = new InMemoryUserRepository();

        StockOrderService service = new StockOrderService(carRepository, orderRepository, userRepository);
        userRepository.save(client);

        Car car = createCar();
        carRepository.save(car);

        assertThrows(DomainValidationException.class, () -> service.createOrder(client.getId(), car.getId()));
    }
}
