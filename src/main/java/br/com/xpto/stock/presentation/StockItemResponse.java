package br.com.xpto.stock.presentation;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record StockItemResponse(
    Long id,
    String name,
    String stockItemType,
    String stockItemMeasureUnit,
    BigDecimal totalBalance,
    BigDecimal reservedBalance,
    BigDecimal availableBalance,
    BigDecimal unitPrice,
    LocalDateTime createdAt,
    LocalDateTime updatedAt) {}
