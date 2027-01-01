package br.com.xpto.serviceorder.presentation;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record CreateServiceOrderRequest(
    @NotNull(message = "Customer ID is required")
        @Positive(message = "Customer ID must be positive.")
        Long customerId,
    @NotNull(message = "Vehicle ID is required")
        @Positive(message = "Vehicle ID must be positive.")
        Long vehicleId,
    @NotBlank(message = "Reported problem is required")
        @Size(max = 1000, message = "Reported problem must have at most 1000 characters")
        String reportedProblem) {}
