package ru.nagirniy.domain.entity.cars;

import ru.nagirniy.domain.entity.valueObjects.ComponentType;

import java.util.Map;

public class CarConfiguration {
    private final CarModel carModel;
    private final Map<ComponentType, ComponentOption> options;

    public CarConfiguration(CarModel carModel, Map<ComponentType, ComponentOption> options){
        this.carModel = carModel;
        this.options = options;
    }

    public CarModel getCarModel(){
        return this.carModel;
    }

    public Map<ComponentType, ComponentOption> getOptions(){
        return this.options;
    }

    public double calculatePrice(){
        double extraPrice = 0;

        for (ComponentOption option : options.values()){
            extraPrice += option.getPrice();
        }

        return carModel.getPrice() + extraPrice;
    }

}
