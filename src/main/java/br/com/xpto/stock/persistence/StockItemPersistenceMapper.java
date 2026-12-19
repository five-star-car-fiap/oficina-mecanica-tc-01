package br.com.xpto.stock.persistence;

import br.com.xpto.stock.domain.StockItem;
import org.springframework.stereotype.Component;

@Component
public class StockItemPersistenceMapper {

  public StockItemJpaEntity toEntity(StockItem item) {
    return StockItemJpaEntity.builder()
        .id(item.id())
        .sku(item.sku())
        .name(item.name())
        .stockItemType(item.stockItemType())
        .stockItemMeasureUnit(item.stockItemMeasureUnit())
        .totalBalance(item.totalBalance())
        .reservedBalance(item.reservedBalance())
        .unitPrice(item.unitPrice())
        .createdAt(item.createdAt())
        .updatedAt(item.updatedAt())
        .build();
  }

  public StockItem toDomain(StockItemJpaEntity entity) {
    return new StockItem.Builder()
        .id(entity.getId())
        .sku(entity.getSku())
        .name(entity.getName())
        .stockItemType(entity.getStockItemType())
        .stockItemMeasureUnit(entity.getStockItemMeasureUnit())
        .totalBalance(entity.getTotalBalance())
        .reservedBalance(entity.getReservedBalance())
        .unitPrice(entity.getUnitPrice())
        .createdAt(entity.getCreatedAt())
        .updatedAt(entity.getUpdatedAt())
        .build();
  }
}
