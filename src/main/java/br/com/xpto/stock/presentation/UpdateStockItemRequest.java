package br.com.xpto.stock.presentation;

import br.com.xpto.stock.domain.StockItem;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record UpdateStockItemRequest(
    @NotBlank(message = "Name is required")
        @Size(max = StockItem.MAX_NAME_LENGTH, message = "Name must have at most 255 characters")
        String name,
    @NotNull(message = "Unit price is required")
        @DecimalMin(value = "0.00", message = "Unit price must be greater than or equal to 0.00")
        @DecimalMax(
            value = StockItem.MAX_UNIT_PRICE,
            message = "Unit price must not exceed 9999999999.99")
        @Digits(
            integer = Integer.MAX_VALUE,
            fraction = StockItem.UNIT_PRICE_FRACTION_DIGITS,
            message = "Unit price must have at most 2 decimal places")
        BigDecimal unitPrice) {}
