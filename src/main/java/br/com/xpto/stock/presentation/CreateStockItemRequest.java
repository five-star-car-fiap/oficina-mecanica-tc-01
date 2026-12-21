package br.com.xpto.stock.presentation;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record CreateStockItemRequest(
    @NotBlank(message = "SKU is required")
        @Size(min = 5, max = 40, message = "SKU must be between 5 and 40 characters")
        @Pattern(
            regexp = "^[A-Z0-9]+(?:-[A-Z0-9]+)*-(?:PART|SUPPLY)$",
            message = "SKU must follow the MANUFACTURER-CODE-(PART|SUPPLY) pattern")
        String sku,
    @NotBlank(message = "Name is required") String name,
    @NotBlank(message = "Stock item type is required") String stockItemType,
    @NotBlank(message = "Stock item measure unit is required") String stockItemMeasureUnit,
    @NotNull(message = "Total balance is required")
        @DecimalMin(
            value = "0.000",
            message = "Total balance must be greater than or equal to 0.000")
        BigDecimal totalBalance,
    @NotNull(message = "Unit price is required")
        @DecimalMin(value = "0.00", message = "Unit price must be greater than or equal to 0.00")
        BigDecimal unitPrice) {}
