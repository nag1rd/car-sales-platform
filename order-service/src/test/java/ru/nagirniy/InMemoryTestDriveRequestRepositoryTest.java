package ru.nagirniy;

import org.junit.jupiter.api.Test;
import ru.nagirniy.domain.entity.orders.TestDriveRequest;
import ru.nagirniy.infrastructure.repository.InMemoryTestDriveRequestRepository;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class InMemoryTestDriveRequestRepositoryTest {

    private TestDriveRequest createRequest() {
        return new TestDriveRequest(
                UUID.randomUUID(),
                UUID.randomUUID(),
                UUID.randomUUID(),
                LocalDateTime.of(2026, 10, 10, 12, 0)
        );
    }
    @Test
    void saveRequest(){
        TestDriveRequest request = createRequest();

        InMemoryTestDriveRequestRepository repository = new InMemoryTestDriveRequestRepository();

        repository.save(request);

        TestDriveRequest testD = repository.findById(request.getId());

        assertEquals(request.getId(), testD.getId());
    }

}
