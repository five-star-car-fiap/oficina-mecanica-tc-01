package br.com.xpto.vehicle.presentation.request;

import br.com.xpto.vehicle.application.command.UpdateVehicleCommand;

public record UpdateVehicleRequest(String plate, String model, String color, Integer manufacturingYear) {
    public UpdateVehicleCommand toCommand(Long id){
        return new UpdateVehicleCommand(
                id,
                plate(),
                model(),
                color(),
                manufacturingYear()
        );
    }

}
