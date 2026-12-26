package br.com.xpto.user.presentation;

import br.com.xpto.user.domain.State;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record AddressRequest(
    @NotBlank(message = "Street is required.")
        @Size(max = 255, message = "Street must not exceed 255 characters.")
        String street,
    @NotBlank(message = "Number is required.")
        @Size(max = 6, message = "Number must not exceed 6 characters.")
        String number,
    @Size(max = 255, message = "Complement must not exceed 255 characters.") String complement,
    @NotBlank(message = "Zip code is required.")
        @Pattern(regexp = "^[0-9]{8}$", message = "Invalid zip code.")
        String zipCode,
    @NotBlank(message = "Neighborhood is required.")
        @Size(max = 50, message = "Neighborhood must not exceed 50 characters.")
        @Pattern(regexp = "^[\\p{L}\\p{M}0-9 .'-]+$", message = "Invalid neighborhood.")
        String neighborhood,
    @NotBlank(message = "City is required.")
        @Size(max = 100, message = "City must not exceed 100 characters.")
        @Pattern(regexp = "^[\\p{L}]+(?:[ '’-][\\p{L}]+)*$", message = "Invalid city name.")
        String city,
    @NotNull(message = "State is required.") State state) {}
