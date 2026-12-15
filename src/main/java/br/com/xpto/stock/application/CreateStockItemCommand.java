package br.com.xpto.stock.application;

import br.com.xpto.stock.domain.StockItemMeasureUnit;
import br.com.xpto.stock.domain.StockItemType;
import java.math.BigDecimal;

public record CreateStockItemCommand(
    String sku,
    String name,
    StockItemType stockItemType,
    StockItemMeasureUnit stockItemMeasureUnit,
    BigDecimal totalBalance,
    BigDecimal unitPrice) {}
