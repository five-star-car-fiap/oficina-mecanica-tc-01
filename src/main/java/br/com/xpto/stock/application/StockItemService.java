package br.com.xpto.stock.application;

import br.com.xpto.shared.exception.ResourceNotFoundException;
import br.com.xpto.stock.domain.StockItem;
import br.com.xpto.stock.persistence.StockItemJpaEntity;
import br.com.xpto.stock.persistence.StockItemJpaRepository;
import br.com.xpto.stock.persistence.StockItemPersistenceMapper;
import java.time.LocalDateTime;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class StockItemService {

  private final StockItemJpaRepository repository;
  private final StockItemPersistenceMapper persistenceMapper;

  public StockItemService(
      StockItemJpaRepository repository, StockItemPersistenceMapper persistenceMapper) {
    this.repository = repository;
    this.persistenceMapper = persistenceMapper;
  }

  @Transactional(readOnly = true)
  public StockItem getStockItemById(long id) {
    StockItemJpaEntity entity =
        repository
            .findById(id)
            .orElseThrow(
                () -> new ResourceNotFoundException(
                    "Stock item with ID %d was not found.".formatted(id)));
    return persistenceMapper.toDomain(entity);
  }

  @Transactional(readOnly = true)
  public StockItem getStockItemBySku(String sku) {
    StockItemJpaEntity entity =
        repository
            .findBySku(sku)
            .orElseThrow(
                () -> new ResourceNotFoundException(
                    "Stock item with SKU %s was not found.".formatted(sku)));
    return persistenceMapper.toDomain(entity);
  }

  @Transactional
  public StockItem create(CreateStockItemCommand command) {
    LocalDateTime now = LocalDateTime.now();
    StockItem item =
        StockItem.createNew(
            command.sku(),
            command.name(),
            command.stockItemType(),
            command.stockItemMeasureUnit(),
            command.totalBalance(),
            command.unitPrice(),
            now);

    StockItemJpaEntity savedEntity = repository.save(persistenceMapper.toEntity(item));
    return persistenceMapper.toDomain(savedEntity);
  }

  @Transactional
  public boolean existsBySku(String sku) {
    return repository.existsBySku(sku);
  }
}
