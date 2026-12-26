package br.com.xpto.stock.presentation;

import java.util.List;

public record StockPageResponse(
    List<StockItemResponse> content,
    int page,
    int size,
    long totalElements,
    int totalPages) {}
