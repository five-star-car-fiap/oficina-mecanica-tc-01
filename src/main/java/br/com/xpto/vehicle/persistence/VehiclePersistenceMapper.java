package br.com.xpto.vehicle.persistence;

import br.com.xpto.vehicle.domain.Vehicle;

public class VehiclePersistenceMapper {

    // 1. Domain -> JpaEntity
    public static VehicleJpaEntity toEntity(Vehicle vehicle){
        return new VehicleJpaEntity(
                vehicle.getId(),
                vehicle.getPlate(),
                vehicle.getModel(),
                vehicle.getColor(),
                vehicle.getManufacturingYear(),
                null,
                null);
    }

    // 2. JpaEntity -> Domain
    public static Vehicle toDomain(VehicleJpaEntity vehicleJpaEntity){
        return new Vehicle(
                vehicleJpaEntity.getId(),
                vehicleJpaEntity.getPlate(),
                vehicleJpaEntity.getModel(),
                vehicleJpaEntity.getColor(),
                vehicleJpaEntity.getManufacturingYear()
        );
    }
}