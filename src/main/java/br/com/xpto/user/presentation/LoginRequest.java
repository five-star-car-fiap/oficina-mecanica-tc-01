package br.com.xpto.user.presentation;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record LoginRequest(
    @NotBlank(message = "Email is required.")
        @Email(message = "Invalid email.")
        @Size(max = 255, message = "Email must not exceed 255 characters.")
        String email,
    @NotBlank(message = "Password is required.")
        @Size(min = 8, message = "Password must have at least 8 characters.")
        @Size(max = 255, message = "Password must not exceed 255 characters.")
        @Pattern(
            regexp = "^(?=.*\\p{L})(?=.*[0-9])(?=.*[^\\p{L}\\p{M}\\p{N}\\s]).*$",
            message =
                "Password must contain at least one letter, one number and one special character.")
        String password) {}
