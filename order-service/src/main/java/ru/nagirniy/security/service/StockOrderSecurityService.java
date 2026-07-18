package ru.nagirniy.security.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.nagirniy.persistence.repository.StockOrderJpaRepository;

import java.util.UUID;

@Service("stockOrderSecurityService")
@RequiredArgsConstructor
public class StockOrderSecurityService {

    private final StockOrderJpaRepository stockOrderJpaRepository;
    private final CurrentUserService currentUserService;

    public boolean canAccessOrder(UUID orderId) {
        if (currentUserService.hasRole("ADMIN") || currentUserService.hasRole("MANAGER")) {
            return true;
        }

        UUID currentUserId = currentUserService.getCurrentUserId();

        return stockOrderJpaRepository.findById(orderId)
                .map(order -> order.getClientId().equals(currentUserId))
                .orElse(false);
    }
}
