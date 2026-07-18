package ru.nagirniy.appilcation.service;

import ru.nagirniy.domain.entity.cars.Car;
import ru.nagirniy.domain.entity.orders.StockOrder;
import ru.nagirniy.domain.entity.users.User;
import ru.nagirniy.domain.entity.valueObjects.OrderStatus;
import ru.nagirniy.domain.entity.valueObjects.UserRole;
import ru.nagirniy.domain.exceptions.DomainValidationException;
import ru.nagirniy.domain.repository.CarRepository;
import ru.nagirniy.domain.repository.StockOrderRepository;
import ru.nagirniy.domain.repository.UserRepository;

import java.util.List;
import java.util.UUID;

public class StockOrderService {
    private final CarRepository carRepository;
    private final StockOrderRepository stockOrderRepository;
    private final UserRepository userRepository;


    public StockOrderService(CarRepository carRepository, StockOrderRepository stockOrderRepository
            , UserRepository userRepository) {
        if (carRepository == null) throw new DomainValidationException("carRepository can't be null");
        if (userRepository == null) throw new DomainValidationException("userRepository can't be null");
        if (stockOrderRepository == null) throw new DomainValidationException("stockOrderRepository can't be null");

        this.carRepository = carRepository;
        this.stockOrderRepository = stockOrderRepository;
        this.userRepository = userRepository;
    }

    public StockOrder createOrder(UUID clientId, UUID carId){
        if (clientId == null) throw new DomainValidationException("clientId can't be null");
        if (carId == null) throw new DomainValidationException("carId can't be null");
        User client = userRepository.findById(clientId);
        if (!client.getRole().isClient()) throw new DomainValidationException("user is not a client");

        Car car =carRepository.findById(carId);
        if (!car.isAvailable()) throw new DomainValidationException("car is not available");

        User manager = findAvailableManager();

        car.reserve();
        carRepository.save(car);

        StockOrder order = new StockOrder(UUID.randomUUID(), clientId, manager.getId(), carId);

        stockOrderRepository.save(order);

        return order;
    }

    public List<StockOrder> findAllForManager(UUID managerId) {
        checkManager(managerId);
        return stockOrderRepository.findAll();
    }

    public StockOrder findByIdForManager(UUID managerId, UUID orderId) {
        checkManager(managerId);

        if (orderId == null) {
            throw new DomainValidationException("orderId can't be null");
        }

        return stockOrderRepository.findById(orderId);
    }

    public void approveByManager(UUID managerId, UUID orderId) {
        checkManager(managerId);
        StockOrder order = getOrder(orderId);
        order.approveByManager();
        stockOrderRepository.save(order);
    }

    public void waitPayment(UUID managerId, UUID orderId) {
        checkManager(managerId);
        StockOrder order = getOrder(orderId);
        order.waitPayment();
        stockOrderRepository.save(order);
    }

    public void markPaidByManager(UUID managerId, UUID orderId) {
        checkManager(managerId);
        StockOrder order = getOrder(orderId);
        order.markPaid();
        stockOrderRepository.save(order);
    }

    public void markReadyForDelivery(UUID managerId, UUID orderId) {
        checkManager(managerId);
        StockOrder order = getOrder(orderId);
        order.markReadyForDelivery();
        stockOrderRepository.save(order);
    }

    public void completeByManager(UUID managerId, UUID orderId) {
        checkManager(managerId);
        StockOrder order = getOrder(orderId);
        order.complete();
        stockOrderRepository.save(order);
    }

    public void cancelByManager(UUID managerId, UUID orderId) {
        checkManager(managerId);
        StockOrder order = getOrder(orderId);
        order.cancel();
        stockOrderRepository.save(order);
    }

    private StockOrder getOrder(UUID orderId) {
        if (orderId == null) {
            throw new DomainValidationException("orderId can't be null");
        }
        return stockOrderRepository.findById(orderId);
    }


    private void checkManager(UUID userId) {
        User user = userRepository.findById(userId);
        if (user.getRole() != UserRole.Manager) {
            throw new DomainValidationException("user is not manager");
        }
    }


    private User findAvailableManager(){
        List<User> managers = userRepository.findAllByRole(UserRole.Manager);

        if (managers.isEmpty()) throw new DomainValidationException("no managers in company)) ");

        List<StockOrder> orders = stockOrderRepository.findAll();

        for (User manager : managers){
            boolean hasActiveOrder = hasActiveOrder(manager.getId(), orders);

            if (!hasActiveOrder){
                return manager;
            }
        }

        throw new DomainValidationException("no available managers");
    }


    private boolean hasActiveOrder(UUID managerId, List<StockOrder> orders){
        for(StockOrder order : orders){
            if (!managerId.equals(order.getManagerId())) continue;

            OrderStatus status = order.getStatus();

            if (status == null){
                return true;
            }

            if (!status.isCompleted() && !status.isCanceled()){
                return true;
            }
        }
        return false;
    }

}
