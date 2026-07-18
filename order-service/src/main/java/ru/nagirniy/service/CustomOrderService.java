package ru.nagirniy.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.nagirniy.api.dto.request.CreateCarConfigurationOptionRequestDto;
import ru.nagirniy.api.dto.request.CreateCustomOrderRequestDto;
import ru.nagirniy.domain.entity.valueObjects.OrderStatus;
import ru.nagirniy.messaging.event.OrderSentForApprovalEvent;
import ru.nagirniy.messaging.event.OrderType;
import ru.nagirniy.messaging.outbox.OutboxEventService;
import ru.nagirniy.persistence.entity.CarConfigurationEntity;
import ru.nagirniy.persistence.entity.CarConfigurationOptionEntity;
import ru.nagirniy.persistence.entity.CarModelEntity;
import ru.nagirniy.persistence.entity.ComponentOptionEntity;
import ru.nagirniy.persistence.entity.CustomOrderEntity;
import ru.nagirniy.persistence.repository.CarConfigurationJpaRepository;
import ru.nagirniy.persistence.repository.CarConfigurationOptionJpaRepository;
import ru.nagirniy.persistence.repository.CarModelJpaRepository;
import ru.nagirniy.persistence.repository.ComponentOptionJpaRepository;
import ru.nagirniy.persistence.repository.CustomOrderJpaRepository;
import ru.nagirniy.security.service.CurrentUserPersistenceService;
import ru.nagirniy.security.service.CurrentUserService;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CustomOrderService {

    private final CustomOrderJpaRepository customOrderJpaRepository;
    private final CarConfigurationJpaRepository carConfigurationJpaRepository;
    private final CarConfigurationOptionJpaRepository carConfigurationOptionJpaRepository;
    private final CarModelJpaRepository carModelJpaRepository;
    private final ComponentOptionJpaRepository componentOptionJpaRepository;
    private final CurrentUserService currentUserService;
    private final CurrentUserPersistenceService currentUserPersistenceService;
    private final OutboxEventService outboxEventService;

    public CustomOrderEntity create(CreateCustomOrderRequestDto request) {
        currentUserPersistenceService.ensureCurrentUserExists();

        CarModelEntity carModel = carModelJpaRepository.findById(request.getCarModelId())
                .orElseThrow();

        CarConfigurationEntity configuration = new CarConfigurationEntity();
        configuration.setCarModel(carModel);
        CarConfigurationEntity savedConfiguration = carConfigurationJpaRepository.save(configuration);

        for (CreateCarConfigurationOptionRequestDto optionRequest : request.getOptions()) {
            ComponentOptionEntity componentOption = componentOptionJpaRepository.findById(optionRequest.getComponentOptionId())
                    .orElseThrow();

            CarConfigurationOptionEntity configurationOption = new CarConfigurationOptionEntity();
            configurationOption.setCarConfiguration(savedConfiguration);
            configurationOption.setComponentType(optionRequest.getComponentType());
            configurationOption.setComponentOption(componentOption);
            carConfigurationOptionJpaRepository.save(configurationOption);
        }

        CustomOrderEntity customOrder = new CustomOrderEntity();
        customOrder.setClientId(currentUserService.getCurrentUserId());
        customOrder.setManagerId(request.getManagerId());
        customOrder.setCarConfiguration(savedConfiguration);
        customOrder.setStatus(OrderStatus.Issued);

        return customOrderJpaRepository.save(customOrder);
    }

    public List<CustomOrderEntity> findAllVisibleForCurrentUser() {
        if (currentUserService.hasRole("ADMIN") || currentUserService.hasRole("MANAGER")) {
            return customOrderJpaRepository.findAll();
        }

        return customOrderJpaRepository.findAllByClientId(currentUserService.getCurrentUserId());
    }

    public CustomOrderEntity findByIdVisibleForCurrentUser(UUID id) {
        CustomOrderEntity order = customOrderJpaRepository.findById(id).orElseThrow();

        if (currentUserService.hasRole("ADMIN") || currentUserService.hasRole("MANAGER")) {
            return order;
        }

        if (!order.getClientId().equals(currentUserService.getCurrentUserId())) {
            throw new org.springframework.security.access.AccessDeniedException("Access denied");
        }

        return order;
    }

    public CustomOrderEntity cancel(UUID id) {
        CustomOrderEntity order = customOrderJpaRepository.findById(id).orElseThrow();

        if (!currentUserService.hasRole("ADMIN") && !order.getClientId().equals(currentUserService.getCurrentUserId())) {
            throw new org.springframework.security.access.AccessDeniedException("Access denied");
        }

        order.setStatus(OrderStatus.Canceled);
        return customOrderJpaRepository.save(order);
    }

    @Transactional
    public CustomOrderEntity markPaid(UUID id) {
        CustomOrderEntity order = customOrderJpaRepository.findById(id).orElseThrow();
        order.setStatus(OrderStatus.Paid);

        List<UUID> componentIds = carConfigurationOptionJpaRepository.findAllByCarConfigurationId(order.getCarConfiguration().getId())
                .stream()
                .map(option -> option.getComponentOption().getId())
                .toList();

        OrderSentForApprovalEvent event = new OrderSentForApprovalEvent(
                UUID.randomUUID(),
                order.getId(),
                OrderType.CUSTOM_ORDER,
                null,
                order.getCarConfiguration().getCarModel().getId(),
                componentIds,
                UUID.randomUUID().toString()
        );

        outboxEventService.saveEvent("OrderSentForApproval", "CustomOrder", order.getId(), event.traceId(), event);
        return customOrderJpaRepository.save(order);
    }

    public void handleStorageApproved(UUID id) {
        CustomOrderEntity order = customOrderJpaRepository.findById(id).orElseThrow();
        order.setStatus(OrderStatus.ReadyForDelivery);
        customOrderJpaRepository.save(order);
    }

    public void handleStorageRejected(UUID id) {
        CustomOrderEntity order = customOrderJpaRepository.findById(id).orElseThrow();
        order.setStatus(OrderStatus.Canceled);
        customOrderJpaRepository.save(order);
    }
}
