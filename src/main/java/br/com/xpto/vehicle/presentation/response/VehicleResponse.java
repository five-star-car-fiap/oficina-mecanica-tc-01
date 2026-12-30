package br.com.xpto.vehicle.presentation.response;

public record VehicleResponse(Long id, String plate, String model, String color, Integer manufacturingYear) {
}
