package ru.nagirniy;

import org.junit.jupiter.api.Test;
import ru.nagirniy.appilcation.service.CarConfiguratorService;
import ru.nagirniy.domain.entity.cars.CarConfiguration;
import ru.nagirniy.domain.entity.cars.CarModel;
import ru.nagirniy.domain.entity.cars.ComponentOption;
import ru.nagirniy.domain.entity.valueObjects.ComponentType;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class CarComponentTest {

    @Test
    void validConfigurationTest() {
        UUID bmw320iId = UUID.randomUUID();
        UUID bmw330iId = UUID.randomUUID();

        CarModel model = new CarModel(
                bmw320iId,
                "BMW",
                "320i",
                3_000_000,
                List.of(
                        ComponentType.Wheels,
                        ComponentType.Transmission,
                        ComponentType.SteeringWheel,
                        ComponentType.Interior
                )
        );

        ComponentOption wheels = new ComponentOption(
                UUID.randomUUID(),
                ComponentType.Wheels,
                "19 M-Sport",
                95000,
                List.of(bmw320iId, bmw330iId)
        );

        ComponentOption transmission = new ComponentOption(
                UUID.randomUUID(),
                ComponentType.Transmission,
                "Automatic 8AT",
                0,
                List.of(bmw320iId, bmw330iId)
        );

        ComponentOption steering = new ComponentOption(
                UUID.randomUUID(),
                ComponentType.SteeringWheel,
                "M-Sport Heated",
                25000,
                List.of(bmw320iId, bmw330iId)
        );

        ComponentOption interior = new ComponentOption(
                UUID.randomUUID(),
                ComponentType.Interior,
                "Dakota",
                110000,
                List.of(bmw320iId, bmw330iId)
        );

        Map<ComponentType, ComponentOption> options = new HashMap<>();
        options.put(ComponentType.Wheels, wheels);
        options.put(ComponentType.Transmission, transmission);
        options.put(ComponentType.SteeringWheel, steering);
        options.put(ComponentType.Interior, interior);

        CarConfiguratorService service = new CarConfiguratorService();

        CarConfiguration configuration = service.configuration(model, options);

        assertEquals(3_230_000, configuration.calculatePrice());
    }
}
