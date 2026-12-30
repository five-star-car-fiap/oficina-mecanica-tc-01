package br.com.xpto.servicecatalog.presentation;

import br.com.xpto.servicecatalog.domain.ServiceCatalogItem;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record CreateServiceRequest(
    @Schema(example = "Wheel alignment")
        @NotNull(message = "Name is required")
        @Pattern(regexp = "(?s).*\\P{javaWhitespace}.*", message = "Name is required")
        @Size(
            max = ServiceCatalogItem.NAME_MAX_LENGTH,
            message = "Name must have at most 255 characters")
        String name,
    @Schema(description = "Service unit price with up to two decimal places", example = "125.50")
        @NotNull(message = "Unit price is required")
        @DecimalMin(value = "0", message = "Unit price must be non-negative")
        @DecimalMax(value = ServiceCatalogItem.MAX_UNIT_PRICE)
        @Digits(
            integer = ServiceCatalogItem.PRICE_PRECISION - ServiceCatalogItem.PRICE_SCALE,
            fraction = ServiceCatalogItem.PRICE_SCALE,
            message = "Unit price must have at most 10 integer digits and 2 decimal places")
        BigDecimal unitPrice) {}
