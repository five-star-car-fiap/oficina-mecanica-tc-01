package br.com.xpto.vehicle.presentation.request;

import br.com.xpto.vehicle.application.command.CreateVehicleCommand;
import jakarta.validation.constraints.*;
import java.util.Locale;

public record CreateVehicleRequest(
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
    public CreateVehicleRequest {
        plate = plate == null
                ? null
                : plate.replaceAll("[\\s-]", "").toUpperCase(Locale.ROOT);
    }

    public CreateVehicleCommand toCommand() {
        return new CreateVehicleCommand(
                plate(),
                model(),
                color(),
                manufacturingYear()
        );
    }
}