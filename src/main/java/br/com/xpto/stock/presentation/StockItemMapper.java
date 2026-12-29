package br.com.xpto.stock.presentation;

import br.com.xpto.stock.application.CreateStockItemCommand;
import br.com.xpto.stock.application.UpdateStockItemCommand;
import br.com.xpto.stock.domain.StockItem;
import br.com.xpto.stock.domain.StockItemMeasureUnit;
import br.com.xpto.stock.domain.StockItemType;
import java.util.Locale;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Component;

@Component
public class StockItemMapper {

  public CreateStockItemCommand toCommand(CreateStockItemRequest request) {
    return new CreateStockItemCommand(
        request.sku(),
        request.name(),
        parseType(request.stockItemType()),
        parseMeasureUnit(request.stockItemMeasureUnit()),
        request.totalBalance(),
        request.unitPrice());
  }

  public UpdateStockItemCommand toCommand(long id, UpdateStockItemRequest request) {
    return new UpdateStockItemCommand(id, request.name(), request.unitPrice());
  }

  public StockItemResponse toResponse(StockItem item) {
    return new StockItemResponse(
        item.id(),
        item.sku(),
        item.name(),
        item.stockItemType().toString(),
        item.stockItemMeasureUnit().toString(),
        item.totalBalance(),
        item.reservedBalance(),
        item.availableBalance(),
        item.unitPrice(),
        item.createdAt(),
        item.updatedAt());
  }

  public StockPageResponse toPageResponse(Page<StockItem> page) {
    var items = page.map(this::toResponse);
    return new StockPageResponse(
        items.getContent(),
        items.getNumber(),
        items.getSize(),
        items.getTotalElements(),
        items.getTotalPages());
  }

  private StockItemType parseType(String raw) {
    if (raw == null || raw.isBlank()) {
      throw new IllegalArgumentException("stockItemType is required");
    }
    try {
      return StockItemType.valueOf(raw.trim().toUpperCase(Locale.ROOT));
    } catch (IllegalArgumentException ex) {
      throw new IllegalArgumentException("Invalid stockItemType: " + raw);
    }
  }

  private StockItemMeasureUnit parseMeasureUnit(String raw) {
    if (raw == null || raw.isBlank()) {
      throw new IllegalArgumentException("stockItemMeasureUnit is required");
    }
    try {
      return StockItemMeasureUnit.valueOf(raw.trim().toUpperCase(Locale.ROOT));
    } catch (IllegalArgumentException ex) {
      throw new IllegalArgumentException("Invalid stockItemMeasureUnit: " + raw);
    }
  }
}
