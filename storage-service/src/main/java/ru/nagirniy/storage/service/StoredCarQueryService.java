package ru.nagirniy.storage.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.nagirniy.storage.persistence.entity.StoredCarEntity;
import ru.nagirniy.storage.persistence.repository.StoredCarJpaRepository;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class StoredCarQueryService {

    private final StoredCarJpaRepository storedCarJpaRepository;

    public List<StoredCarEntity> findAllAvailable() {
        return storedCarJpaRepository.findAllByAvailableTrue();
    }

    public StoredCarEntity findAvailableById(UUID id) {
        return storedCarJpaRepository.findByIdAndAvailableTrue(id).orElseThrow();
    }
}
