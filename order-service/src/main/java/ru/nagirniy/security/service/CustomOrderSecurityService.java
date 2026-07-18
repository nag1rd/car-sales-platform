package ru.nagirniy.security.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.nagirniy.persistence.repository.CustomOrderJpaRepository;

import java.util.UUID;

@Service("customOrderSecurityService")
@RequiredArgsConstructor
public class CustomOrderSecurityService {

    private final CustomOrderJpaRepository customOrderJpaRepository;
    private final CurrentUserService currentUserService;

    public boolean canAccessOrder(UUID orderId) {
        if (currentUserService.hasRole("ADMIN") || currentUserService.hasRole("MANAGER")) {
            return true;
        }

        UUID currentUserId = currentUserService.getCurrentUserId();

        return customOrderJpaRepository.findById(orderId)
                .map(order -> order.getClientId().equals(currentUserId))
                .orElse(false);
    }
}
