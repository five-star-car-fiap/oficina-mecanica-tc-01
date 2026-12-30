package br.com.xpto.vehicle.application.command;

public record UpdateVehicleCommand(Long id, String plate, String model, String color, Integer manufacturingYear) {
}
