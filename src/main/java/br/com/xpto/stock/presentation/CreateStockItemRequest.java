package br.com.xpto.stock.presentation;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public record CreateStockItemRequest(
    @NotBlank String sku,
    @NotBlank String name,
    @NotBlank String stockItemType,
    @NotBlank String stockItemMeasureUnit,
    @NotNull @DecimalMin("0.000") BigDecimal totalBalance,
    @NotNull @DecimalMin("0.00") BigDecimal unitPrice) {}
