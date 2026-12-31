package br.com.xpto.stock.application;

import java.math.BigDecimal;

public record UpdateStockItemCommand(long id, String name, BigDecimal unitPrice) {}
