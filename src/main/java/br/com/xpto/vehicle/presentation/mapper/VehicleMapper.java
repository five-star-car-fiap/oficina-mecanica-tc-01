package br.com.xpto.vehicle.presentation.mapper;

import br.com.xpto.vehicle.domain.Vehicle;
import br.com.xpto.vehicle.presentation.response.VehicleResponse;

public class VehicleMapper {
    public static VehicleResponse toResponse(Vehicle vehicle){
        return new VehicleResponse(
                vehicle.getId(),
                vehicle.getPlate(),
                vehicle.getModel(),
                vehicle.getColor(),
                vehicle.getManufacturingYear()
        );
    }
}
