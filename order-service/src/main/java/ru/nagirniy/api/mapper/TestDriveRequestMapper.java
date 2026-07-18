package ru.nagirniy.api.mapper;

import org.springframework.stereotype.Component;
import ru.nagirniy.api.dto.response.TestDriveRequestResponseDto;
import ru.nagirniy.persistence.entity.TestDriveRequestEntity;

@Component
public class TestDriveRequestMapper {

    public TestDriveRequestResponseDto toDto(TestDriveRequestEntity entity) {
        TestDriveRequestResponseDto dto = new TestDriveRequestResponseDto();
        dto.setId(entity.getId());
        dto.setClientId(entity.getClientId());
        dto.setCarId(entity.getCarId());
        dto.setStartAt(entity.getStartAt());
        return dto;
    }
}
