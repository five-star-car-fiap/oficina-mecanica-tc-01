package br.com.xpto.vehicle.presentation.request;

import br.com.xpto.vehicle.application.command.UpdateVehicleCommand;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import java.util.Locale;

public record UpdateVehicleRequest(
        @NotBlank(message = "Plate is required.")
        @Pattern(
                regexp = "^[A-Z]{3}[0-9][A-Z0-9][0-9]{2}$",
                message = "Plate is not in a valid format."
        )
        String plate,
        @NotBlank(message = "Model is required.")
        String model,
        @NotBlank(message = "Color is required.")
        String color,

        @NotNull(message = "Manufacturing year is required.")
        @Min(value = 1769, message = "Manufacturing year cannot be lower than 1769.")
        Integer manufacturingYear
) {
    public UpdateVehicleRequest{
        plate = plate == null ? null : plate.replaceAll("[\\s-]","").toUpperCase(Locale.ROOT);
    }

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