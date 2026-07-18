package ru.nagirniy;

import org.junit.jupiter.api.Test;
import ru.nagirniy.appilcation.service.CustomOrderService;
import ru.nagirniy.appilcation.service.TestDriveService;
import ru.nagirniy.domain.entity.cars.CarConfiguration;
import ru.nagirniy.domain.entity.cars.CarModel;
import ru.nagirniy.domain.entity.cars.ComponentOption;
import ru.nagirniy.domain.entity.orders.CustomOrder;
import ru.nagirniy.domain.entity.users.User;
import ru.nagirniy.domain.entity.valueObjects.ComponentType;
import ru.nagirniy.domain.entity.valueObjects.OrderStatus;
import ru.nagirniy.domain.entity.valueObjects.UserRole;
import ru.nagirniy.domain.exceptions.DomainValidationException;
import ru.nagirniy.infrastructure.repository.InMemoryCustomOrderRepository;
import ru.nagirniy.infrastructure.repository.InMemoryUserRepository;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;


public class CustomOrderServiceTest {

    @Test
    void createCustomOrderTest() {
        InMemoryCustomOrderRepository orderRepository = new InMemoryCustomOrderRepository();
        InMemoryUserRepository userRepository = new InMemoryUserRepository();
        CustomOrderService service = new CustomOrderService(orderRepository, userRepository);

        User client = new User(UUID.randomUUID(), UserRole.Client);
        User manager = new User(UUID.randomUUID(), UserRole.Manager);
        CarConfiguration configuration = createConfiguration();

        userRepository.save(client);
        userRepository.save(manager);

        CustomOrder order = service.createOrder(client.getId(), configuration);

        assertNotNull(order);
        assertNotNull(order.getId());
        assertEquals(client.getId(), order.getClientId());
        assertEquals(manager.getId(), order.getManagerId());
        assertEquals(configuration, order.getConfiguration());
    }

    private CarConfiguration createConfiguration() {
        UUID modelId = UUID.randomUUID();

        CarModel model = new CarModel(
                UUID.randomUUID(),
                "BMW",
                "320i",
                3000000,
                List.of(ComponentType.Wheels, ComponentType.Interior)
        );

        ComponentOption wheels = new ComponentOption(
                UUID.randomUUID(),
                ComponentType.Wheels,
                "18 Aero",
                45000,
                List.of(modelId)
        );

        ComponentOption interior = new ComponentOption(
                UUID.randomUUID(),
                ComponentType.Interior,
                "Dakota",
                110000,
                List.of(modelId)
        );

        return new CarConfiguration(
                model,
                Map.of(ComponentType.Wheels, wheels, ComponentType.Interior, interior)
        );
    }

    private CustomOrder createOrder() {
        return new CustomOrder(
                UUID.randomUUID(),
                UUID.randomUUID(),
                UUID.randomUUID(),
                createConfiguration()
        );
    }

    @Test
    void approveByWarehouseTest() {
        CustomOrder order = createOrder();

        order.approveByWarehouse();

        assertEquals(OrderStatus.WarehouseApproved, order.getStatus());
    }

    @Test
    void waitPaymentTest() {
        CustomOrder order = createOrder();

        order.approveByWarehouse();
        order.waitPayment();

        assertEquals(OrderStatus.WaitingPayment, order.getStatus());
    }

    @Test
    void markPaidTest() {
        CustomOrder order = createOrder();

        order.approveByWarehouse();
        order.waitPayment();
        order.markPaid();

        assertEquals(OrderStatus.Paid, order.getStatus());
    }

    @Test
    void waitDeliveryTest() {
        CustomOrder order = createOrder();

        order.approveByWarehouse();
        order.waitPayment();
        order.markPaid();
        order.waitDelivery();

        assertEquals(OrderStatus.WaitingDelivery, order.getStatus());
    }

    @Test
    void markReadyForDeliveryTest() {
        CustomOrder order = createOrder();

        order.approveByWarehouse();
        order.waitPayment();
        order.markPaid();
        order.waitDelivery();
        order.markReadyForDelivery();

        assertEquals(OrderStatus.ReadyForDelivery, order.getStatus());
    }

    @Test
    void completeTest() {
        CustomOrder order = createOrder();

        order.approveByWarehouse();
        order.waitPayment();
        order.markPaid();
        order.waitDelivery();
        order.markReadyForDelivery();
        order.complete();

        assertEquals(OrderStatus.Completed, order.getStatus());
    }

    @Test
    void approveByWarehouseShouldThrowWhenStatusInvalid() {
        CustomOrder order = createOrder();

        order.approveByWarehouse();

        assertThrows(DomainValidationException.class, order::approveByWarehouse);
    }

    @Test
    void managerCanViewOrdersTest() {
        InMemoryCustomOrderRepository orderRepository = new InMemoryCustomOrderRepository();
        InMemoryUserRepository userRepository = new InMemoryUserRepository();
        CustomOrderService service = new CustomOrderService(orderRepository, userRepository);

        UUID managerId = UUID.randomUUID();
        UUID clientId = UUID.randomUUID();

        User manager = new User(managerId, UserRole.Manager);
        User client = new User(clientId, UserRole.Client);

        userRepository.save(manager);
        userRepository.save(client);

        CustomOrder order = new CustomOrder(
                UUID.randomUUID(),
                clientId,
                managerId,
                createConfiguration()
        );

        orderRepository.save(order);

        List<CustomOrder> orders = service.findAllForManager(managerId);

        assertEquals(1, orders.size());
        assertEquals(clientId, orders.get(0).getClientId());
    }

    @Test
    void clientCannotViewOrdersTest() {
        InMemoryCustomOrderRepository orderRepository = new InMemoryCustomOrderRepository();
        InMemoryUserRepository userRepository = new InMemoryUserRepository();
        CustomOrderService service = new CustomOrderService(orderRepository, userRepository);

        UUID clientId = UUID.randomUUID();
        User client = new User(clientId, UserRole.Client);
        userRepository.save(client);

        assertThrows(DomainValidationException.class, () -> service.findAllForManager(clientId)
        );
    }

}
