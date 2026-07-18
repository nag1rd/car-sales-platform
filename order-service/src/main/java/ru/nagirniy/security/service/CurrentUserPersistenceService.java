package ru.nagirniy.security.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.nagirniy.domain.entity.valueObjects.UserRole;
import ru.nagirniy.persistence.entity.UserEntity;
import ru.nagirniy.persistence.repository.UserJpaRepository;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CurrentUserPersistenceService {

    private final CurrentUserService currentUserService;
    private final UserJpaRepository userJpaRepository;

    public void ensureCurrentUserExists() {
        UUID userId = currentUserService.getCurrentUserId();

        if (userJpaRepository.existsById(userId)) {
            return;
        }

        UserEntity user = new UserEntity();
        user.setId(userId);
        user.setRole(getCurrentUserRole());

        userJpaRepository.save(user);
    }

    private UserRole getCurrentUserRole() {
        if (currentUserService.hasRole("ADMIN")) return UserRole.SystemAdmin;
        if (currentUserService.hasRole("WAREHOUSE_ADMIN")) return UserRole.WarehouseAdmin;
        if (currentUserService.hasRole("MANAGER")) return UserRole.Manager;
        return UserRole.Client;
    }
}

