package ru.nagirniy.appilcation.service;

import ru.nagirniy.domain.entity.cars.CarConfiguration;
import ru.nagirniy.domain.entity.cars.CarModel;
import ru.nagirniy.domain.entity.cars.ComponentOption;
import ru.nagirniy.domain.entity.valueObjects.ComponentType;
import ru.nagirniy.domain.exceptions.DomainValidationException;
import ru.nagirniy.domain.exceptions.IncompatibleComponentException;

import java.util.Map;

public class CarConfiguratorService {

    public CarConfiguration configuration(CarModel carModel, Map<ComponentType, ComponentOption> options){
        if (carModel == null) throw new DomainValidationException("carModel can't be null");
        if (options == null || options.isEmpty()) throw new DomainValidationException("options can't be null");

        for (ComponentType type : carModel.getTypes()){
            if (!options.containsKey(type)){
                throw new DomainValidationException("not all components");
            }
        }

        for (ComponentOption option : options.values()){
            if(!option.isCompatible(carModel.getId())){
                throw new IncompatibleComponentException("component not compatible with model");
            }
        }

        return new CarConfiguration(carModel, options);
    }

}
