package br.com.xpto.stock.presentation;

import com.fasterxml.jackson.annotation.JsonFormat;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record StockItemResponse(
    Long id,
    String sku,
    String name,
    String stockItemType,
    String stockItemMeasureUnit,
    BigDecimal totalBalance,
    BigDecimal reservedBalance,
    BigDecimal availableBalance,
    BigDecimal unitPrice,
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
        LocalDateTime createdAt,
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
        LocalDateTime updatedAt) {}
