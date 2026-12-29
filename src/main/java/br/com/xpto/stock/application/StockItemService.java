package br.com.xpto.stock.application;

import br.com.xpto.shared.exception.ResourceNotFoundException;
import br.com.xpto.stock.domain.StockItem;
import br.com.xpto.stock.persistence.StockItemJpaEntity;
import br.com.xpto.stock.persistence.StockItemJpaRepository;
import br.com.xpto.stock.persistence.StockItemPersistenceMapper;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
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
  public Page<StockItem> listStockItems(int page, int size) {
    var pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "id"));
    if (pageable.getOffset() > Integer.MAX_VALUE) {
      long totalElements = repository.count();
      if (pageable.getOffset() >= totalElements) {
        return new PageImpl<>(List.of(), pageable, totalElements);
      }
    }
    return repository.findAll(pageable).map(persistenceMapper::toDomain);
  }

  @Transactional(readOnly = true)
  public StockItem getStockItemById(long id) {
    StockItemJpaEntity entity = repository.findById(id).orElseThrow(() -> stockItemNotFound(id));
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
  public StockItem update(UpdateStockItemCommand command) {
    StockItemJpaEntity entity =
        repository
            .findByIdForUpdate(command.id())
            .orElseThrow(() -> stockItemNotFound(command.id()));
    StockItem item = persistenceMapper.toDomain(entity);
    item.updateDetails(command.name(), command.unitPrice());
    entity.updateDetails(item.name(), item.unitPrice());
    repository.flush();
    return persistenceMapper.toDomain(entity);
  }

  @Transactional
  public boolean existsBySku(String sku) {
    return repository.existsBySku(sku);
  }

  private ResourceNotFoundException stockItemNotFound(long id) {
    return new ResourceNotFoundException("Stock item with ID %d was not found.".formatted(id));
  }
}
