package br.com.xpto.vehicle.application.command;

public record CreateVehicleCommand(String plate, String model, String color, Integer manufacturingYear) {

}
