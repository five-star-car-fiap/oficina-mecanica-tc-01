package br.com.xpto.vehicle.presentation.request;

import br.com.xpto.vehicle.application.command.CreateVehicleCommand;

public record CreateVehicleRequest(String plate, String model, String color, Integer manufacturingYear) {
    public CreateVehicleCommand toCommand(){
        return new CreateVehicleCommand(plate(), model(), color(), manufacturingYear());
    }
}
