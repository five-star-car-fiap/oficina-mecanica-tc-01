package br.com.xpto.user.presentation;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record ContactRequest(
    @NotBlank(message = "Phone is required.")
        @Pattern(regexp = "^[1-9]{2}(?:9[0-9]{8}|[2-5][0-9]{7})$", message = "Invalid phone.")
        String phone) {}
