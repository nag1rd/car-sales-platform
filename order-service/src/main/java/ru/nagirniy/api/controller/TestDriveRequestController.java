package ru.nagirniy.api.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import ru.nagirniy.api.dto.request.CreateTestDriveRequestDto;
import ru.nagirniy.api.dto.response.TestDriveRequestResponseDto;
import ru.nagirniy.api.mapper.TestDriveRequestMapper;
import ru.nagirniy.persistence.entity.TestDriveRequestEntity;
import ru.nagirniy.service.TestDriveRequestService;

@RestController
@RequestMapping("/api/test-drive-requests")
@RequiredArgsConstructor
public class TestDriveRequestController {

    private final TestDriveRequestService testDriveRequestService;
    private final TestDriveRequestMapper testDriveRequestMapper;

    @PostMapping
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public TestDriveRequestResponseDto create(@Valid @RequestBody CreateTestDriveRequestDto request) {
        TestDriveRequestEntity entity = testDriveRequestService.create(request);
        return testDriveRequestMapper.toDto(entity);
    }
}
