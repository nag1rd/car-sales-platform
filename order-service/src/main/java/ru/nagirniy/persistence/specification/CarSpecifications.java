package ru.nagirniy.persistence.specification;

import org.springframework.data.jpa.domain.Specification;
import ru.nagirniy.api.dto.request.CarFilterRequestDto;
import ru.nagirniy.persistence.entity.CarEntity;

import jakarta.persistence.criteria.Predicate;
import java.util.ArrayList;
import java.util.List;

public final class CarSpecifications {

    private CarSpecifications() {
    }

    public static Specification<CarEntity> byFilter(CarFilterRequestDto filter) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            predicates.add(cb.isFalse(root.get("removed")));

            if (filter == null) {
                return cb.and(predicates.toArray(new Predicate[0]));
            }
            if (filter.getMinPrice() != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("price"), filter.getMinPrice()));
            }
            if (filter.getMaxPrice() != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("price"), filter.getMaxPrice()));
            }
            if (hasText(filter.getBrand())) {
                predicates.add(cb.equal(cb.lower(root.get("brand")), filter.getBrand().toLowerCase()));
            }
            if (hasText(filter.getModel())) {
                predicates.add(cb.equal(cb.lower(root.get("model")), filter.getModel().toLowerCase()));
            }
            if (hasText(filter.getBodyType())) {
                predicates.add(cb.equal(cb.lower(root.get("bodyType")), filter.getBodyType().toLowerCase()));
            }
            if (hasText(filter.getFuelType())) {
                predicates.add(cb.equal(cb.lower(root.get("fuelType")), filter.getFuelType().toLowerCase()));
            }
            if (filter.getMinEnginePower() != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("enginePower"), filter.getMinEnginePower()));
            }
            if (filter.getMaxEnginePower() != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("enginePower"), filter.getMaxEnginePower()));
            }
            if (filter.getMinEngineVolume() != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("engineVolume"), filter.getMinEngineVolume()));
            }
            if (filter.getMaxEngineVolume() != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("engineVolume"), filter.getMaxEngineVolume()));
            }
            if (hasText(filter.getGearboxType())) {
                predicates.add(cb.equal(cb.lower(root.get("gearboxType")), filter.getGearboxType().toLowerCase()));
            }
            if (hasText(filter.getDriveType())) {
                predicates.add(cb.equal(cb.lower(root.get("driveType")), filter.getDriveType().toLowerCase()));
            }
            if (hasText(filter.getColor())) {
                predicates.add(cb.equal(cb.lower(root.get("color")), filter.getColor().toLowerCase()));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }

    private static boolean hasText(String value) {
        return value != null && !value.isBlank();
    }
}
