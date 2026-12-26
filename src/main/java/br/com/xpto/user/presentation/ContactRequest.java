package br.com.xpto.user.presentation;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record ContactRequest(
    @NotBlank(message = "Phone is required.")
        @Pattern(regexp = "^[1-9]{2}(?:9[0-9]{8}|[2-5][0-9]{7})$", message = "Invalid phone.")
        String phone,
    @NotBlank(message = "Email is required.")
        @Email(message = "Invalid email.")
        @Size(max = 255, message = "Email must not exceed 255 characters.")
        String email) {}
