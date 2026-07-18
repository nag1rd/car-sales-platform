package ru.nagirniy.appilcation.service;

import ru.nagirniy.domain.entity.cars.CarConfiguration;
import ru.nagirniy.domain.entity.orders.CustomOrder;
import ru.nagirniy.domain.entity.orders.StockOrder;
import ru.nagirniy.domain.entity.users.User;
import ru.nagirniy.domain.entity.valueObjects.OrderStatus;
import ru.nagirniy.domain.entity.valueObjects.UserRole;
import ru.nagirniy.domain.exceptions.DomainValidationException;
import ru.nagirniy.domain.repository.CustomOrderRepository;
import ru.nagirniy.domain.repository.UserRepository;

import java.util.List;
import java.util.UUID;

public class CustomOrderService {
    private final CustomOrderRepository customOrderRepository;
    private final UserRepository userRepository;

    public CustomOrderService(CustomOrderRepository customOrderRepository, UserRepository userRepository) {
        if (customOrderRepository == null) {
            throw new DomainValidationException("customOrderRepository can't be null");
        }
        if (userRepository == null) {
            throw new DomainValidationException("userRepository can't be null");
        }

        this.customOrderRepository = customOrderRepository;
        this.userRepository = userRepository;
    }

    public CustomOrder createOrder(UUID clientId, CarConfiguration carConfiguration) {
        if (clientId == null) {
            throw new DomainValidationException("clientId can't be null");
        }
        if (carConfiguration == null) {
            throw new DomainValidationException("carConfiguration can't be null");
        }

        checkClient(clientId);

        User manager = findAvailableManager();

        CustomOrder order = new CustomOrder(
                UUID.randomUUID(),
                clientId,
                manager.getId(),
                carConfiguration
        );

        customOrderRepository.save(order);
        return order;
    }

    public List<CustomOrder> findAllForManager(UUID managerId) {
        checkManager(managerId);
        return customOrderRepository.findAll();
    }

    public CustomOrder findByIdForManager(UUID managerId, UUID orderId) {
        checkManager(managerId);

        if (orderId == null) {
            throw new DomainValidationException("orderId can't be null");
        }

        return customOrderRepository.findById(orderId);
    }

    public void approveByWarehouse(UUID warehouseAdminId, UUID orderId) {
        checkWarehouseAdmin(warehouseAdminId);
        CustomOrder order = getOrder(orderId);
        order.approveByWarehouse();
        customOrderRepository.save(order);
    }

    public void waitPaymentByManager(UUID managerId, UUID orderId) {
        checkManager(managerId);
        CustomOrder order = getOrder(orderId);
        order.waitPayment();
        customOrderRepository.save(order);
    }

    public void markPaidByManager(UUID managerId, UUID orderId) {
        checkManager(managerId);
        CustomOrder order = getOrder(orderId);
        order.markPaid();
        customOrderRepository.save(order);
    }

    public void waitDeliveryByManager(UUID managerId, UUID orderId) {
        checkManager(managerId);
        CustomOrder order = getOrder(orderId);
        order.waitDelivery();
        customOrderRepository.save(order);
    }

    public void markReadyForDeliveryByManager(UUID managerId, UUID orderId) {
        checkManager(managerId);
        CustomOrder order = getOrder(orderId);
        order.markReadyForDelivery();
        customOrderRepository.save(order);
    }

    public void completeByManager(UUID managerId, UUID orderId) {
        checkManager(managerId);
        CustomOrder order = getOrder(orderId);
        order.complete();
        customOrderRepository.save(order);
    }

    public void cancelByManager(UUID managerId, UUID orderId) {
        checkManager(managerId);
        CustomOrder order = getOrder(orderId);
        order.cancel();
        customOrderRepository.save(order);
    }

    private CustomOrder getOrder(UUID orderId) {
        if (orderId == null) {
            throw new DomainValidationException("orderId can't be null");
        }
        return customOrderRepository.findById(orderId);
    }

    private void checkClient(UUID userId) {
        if (userId == null) {
            throw new DomainValidationException("userId can't be null");
        }

        User user = userRepository.findById(userId);
        if (user.getRole() != UserRole.Client) {
            throw new DomainValidationException("user is not client");
        }
    }

    private void checkManager(UUID userId) {
        if (userId == null) {
            throw new DomainValidationException("userId can't be null");
        }

        User user = userRepository.findById(userId);
        if (user.getRole() != UserRole.Manager) {
            throw new DomainValidationException("user is not manager");
        }
    }

    private void checkWarehouseAdmin(UUID userId) {
        if (userId == null) {
            throw new DomainValidationException("userId can't be null");
        }

        User user = userRepository.findById(userId);
        if (user.getRole() != UserRole.WarehouseAdmin) {
            throw new DomainValidationException("user is not warehouse admin");
        }
    }

    private User findAvailableManager(){
        List<User> managers = userRepository.findAllByRole(UserRole.Manager);

        if (managers.isEmpty()) throw new DomainValidationException("no managers in company)) ");

        List<CustomOrder> orders = customOrderRepository.findAll();

        for (User manager : managers){
            boolean hasActiveOrder = hasActiveOrder(manager.getId(), orders);

            if (!hasActiveOrder){
                return manager;
            }
        }

        throw new DomainValidationException("no available managers");
    }


    private boolean hasActiveOrder(UUID managerId, List<CustomOrder> orders){
        for(CustomOrder order : orders){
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