package ru.nagirniy.storage.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.nagirniy.storage.api.dto.BuildOrderRequestDto;
import ru.nagirniy.storage.domain.BuildOrderStatus;
import ru.nagirniy.storage.persistence.entity.BuildOrderEntity;
import ru.nagirniy.storage.persistence.repository.BuildOrderJpaRepository;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class BuildOrderService {

    private final BuildOrderJpaRepository buildOrderJpaRepository;

    public BuildOrderEntity create(BuildOrderRequestDto request) {
        BuildOrderEntity entity = new BuildOrderEntity();
        apply(entity, request);
        return buildOrderJpaRepository.save(entity);
    }

    public List<BuildOrderEntity> findAll() {
        return buildOrderJpaRepository.findAll();
    }

    public BuildOrderEntity findById(UUID id) {
        return buildOrderJpaRepository.findById(id).orElseThrow();
    }

    public BuildOrderEntity update(UUID id, BuildOrderRequestDto request) {
        BuildOrderEntity entity = buildOrderJpaRepository.findById(id).orElseThrow();
        apply(entity, request);
        return buildOrderJpaRepository.save(entity);
    }

    public void delete(UUID id) {
        BuildOrderEntity entity = buildOrderJpaRepository.findById(id).orElseThrow();
        entity.setRemoved(true);
        buildOrderJpaRepository.save(entity);
    }

    private void apply(BuildOrderEntity entity, BuildOrderRequestDto request) {
        entity.setSourceOrderId(request.sourceOrderId());
        entity.setSourceOrderType(request.sourceOrderType());
        entity.setCarId(request.carId());
        entity.setCarModelId(request.carModelId());
        entity.setRequiredComponentIds(request.requiredComponentIds());
        entity.setWarehouseAdminId(request.warehouseAdminId());
        entity.setStatus(BuildOrderStatus.valueOf(request.status()));
    }
}
