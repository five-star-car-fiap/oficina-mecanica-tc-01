package br.com.xpto.stock.unit.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;

import br.com.xpto.shared.exception.ResourceNotFoundException;
import br.com.xpto.stock.application.CreateStockItemCommand;
import br.com.xpto.stock.application.StockItemService;
import br.com.xpto.stock.application.UpdateStockItemCommand;
import br.com.xpto.stock.domain.StockItem;
import br.com.xpto.stock.domain.StockItemMeasureUnit;
import br.com.xpto.stock.domain.StockItemType;
import br.com.xpto.stock.persistence.StockItemJpaEntity;
import br.com.xpto.stock.persistence.StockItemJpaRepository;
import br.com.xpto.stock.persistence.StockItemPersistenceMapper;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

@ExtendWith(MockitoExtension.class)
@DisplayName("StockItemService - Unit Tests")
class StockItemServiceTest {

  @Mock private StockItemJpaRepository repository;

  @Mock private StockItemPersistenceMapper persistenceMapper;

  @InjectMocks private StockItemService service;

  @Test
  @DisplayName("Should query stock items by page and ascending ID and preserve page totals")
  void shouldListStockItemsInAscendingIdOrder() {
    var pageable = PageRequest.of(1, 2, Sort.by(Sort.Direction.ASC, "id"));
    var entity = new StockItemJpaEntity();
    var item = new StockItem();
    given(repository.findAll(pageable)).willReturn(new PageImpl<>(List.of(entity), pageable, 3));
    given(persistenceMapper.toDomain(entity)).willReturn(item);

    var result = service.listStockItems(1, 2);

    assertThat(result.getPageable()).isEqualTo(pageable);
    assertThat(result.getContent()).containsExactly(item);
    assertThat(result.getTotalElements()).isEqualTo(3);
    assertThat(result.getTotalPages()).isEqualTo(2);
  }

  @Test
  @DisplayName("Should return an empty stock page when an out-of-range offset exceeds the JPA limit")
  void shouldReturnEmptyStockPageForLargeOffset() {
    given(repository.count()).willReturn(40L);

    var result = service.listStockItems(Integer.MAX_VALUE, 20);

    assertThat(result.getNumber()).isEqualTo(Integer.MAX_VALUE);
    assertThat(result.getSize()).isEqualTo(20);
    assertThat(result.getContent()).isEmpty();
    assertThat(result.getTotalElements()).isEqualTo(40);
    assertThat(result.getTotalPages()).isEqualTo(2);
  }

  @Test
  @DisplayName("Should return the mapped stock item for an existing ID")
  void shouldReturnStockItemById() {
    var entity = new StockItemJpaEntity();
    var item = new StockItem();
    given(repository.findById(1L)).willReturn(Optional.of(entity));
    given(persistenceMapper.toDomain(entity)).willReturn(item);

    assertThat(service.getStockItemById(1L)).isSameAs(item);
  }

  @Test
  @DisplayName("Should throw ResourceNotFoundException for an unknown stock item ID")
  void shouldThrowWhenStockItemIdDoesNotExist() {
    given(repository.findById(999L)).willReturn(Optional.empty());

    assertThatThrownBy(() -> service.getStockItemById(999L))
        .isInstanceOf(ResourceNotFoundException.class)
        .hasMessage("Stock item with ID 999 was not found.");
    then(persistenceMapper).shouldHaveNoInteractions();
  }

  @Test
  @DisplayName("Should return the mapped stock item for an existing SKU")
  void shouldReturnStockItemBySku() {
    var sku = "TECFIL-PSL55-PART";
    var entity = new StockItemJpaEntity();
    var item = new StockItem();
    given(repository.findBySku(sku)).willReturn(Optional.of(entity));
    given(persistenceMapper.toDomain(entity)).willReturn(item);

    assertThat(service.getStockItemBySku(sku)).isSameAs(item);
  }

  @Test
  @DisplayName("Should throw ResourceNotFoundException for an unknown stock item SKU")
  void shouldThrowWhenStockItemSkuDoesNotExist() {
    var sku = "UNKNOWN-999-PART";
    given(repository.findBySku(sku)).willReturn(Optional.empty());

    assertThatThrownBy(() -> service.getStockItemBySku(sku))
        .isInstanceOf(ResourceNotFoundException.class)
        .hasMessage("Stock item with SKU UNKNOWN-999-PART was not found.");
    then(persistenceMapper).shouldHaveNoInteractions();
  }

  @Test
  @DisplayName("Should create and persist stock item in expected mapper and repository order")
  void shouldCreateAndPersistStockItem() {
    // Given
    CreateStockItemCommand command =
        new CreateStockItemCommand(
            "TECFIL-PSL55-PART",
            "Engine oil filter",
            StockItemType.PART,
            StockItemMeasureUnit.UNIT,
            new BigDecimal("30.000"),
            new BigDecimal("48.90"));

    StockItemJpaEntity entityToSave = new StockItemJpaEntity();
    StockItemJpaEntity savedEntity = new StockItemJpaEntity();
    LocalDateTime timestamp = LocalDateTime.of(2026, 12, 19, 18, 0, 0);
    StockItem expectedDomain =
        new StockItem.Builder()
            .id(1L)
            .sku("TECFIL-PSL55-PART")
            .name("Engine oil filter")
            .stockItemType(StockItemType.PART)
            .stockItemMeasureUnit(StockItemMeasureUnit.UNIT)
            .totalBalance(new BigDecimal("30.000"))
            .reservedBalance(BigDecimal.ZERO)
            .unitPrice(new BigDecimal("48.90"))
            .createdAt(timestamp)
            .updatedAt(timestamp)
            .build();

    given(persistenceMapper.toEntity(any(StockItem.class))).willReturn(entityToSave);
    given(repository.save(entityToSave)).willReturn(savedEntity);
    given(persistenceMapper.toDomain(savedEntity)).willReturn(expectedDomain);

    // When
    StockItem result = service.create(command);

    // Then
    assertThat(result).isSameAs(expectedDomain);

    ArgumentCaptor<StockItem> itemCaptor = ArgumentCaptor.forClass(StockItem.class);
    InOrder order = inOrder(persistenceMapper, repository);
    order.verify(persistenceMapper).toEntity(itemCaptor.capture());
    order.verify(repository).save(entityToSave);
    order.verify(persistenceMapper).toDomain(savedEntity);

    StockItem createdItem = itemCaptor.getValue();
    assertThat(createdItem.sku()).isEqualTo("TECFIL-PSL55-PART");
    assertThat(createdItem.name()).isEqualTo("Engine oil filter");
    assertThat(createdItem.stockItemType()).isEqualTo(StockItemType.PART);
    assertThat(createdItem.stockItemMeasureUnit()).isEqualTo(StockItemMeasureUnit.UNIT);
    assertThat(createdItem.totalBalance()).isEqualByComparingTo("30.000");
    assertThat(createdItem.reservedBalance()).isEqualByComparingTo("0.000");
    assertThat(createdItem.unitPrice()).isEqualByComparingTo("48.90");
  }

  @Test
  @DisplayName("Should not persist when command has an invalid SKU")
  void shouldNotPersistWhenCommandHasInvalidSku() {
    // Given
    CreateStockItemCommand invalidCommand =
        new CreateStockItemCommand(
            "INVALID-SKU",
            "Engine oil filter",
            StockItemType.PART,
            StockItemMeasureUnit.UNIT,
            new BigDecimal("10.000"),
            new BigDecimal("20.00"));

    // When / Then
    assertThatThrownBy(() -> service.create(invalidCommand))
        .isInstanceOf(IllegalArgumentException.class);

    then(persistenceMapper).should(never()).toEntity(any());
    then(repository).should(never()).save(any());
    then(persistenceMapper).should(never()).toDomain(any());
  }

  @Test
  @DisplayName("Should update the managed stock item and flush before mapping the response")
  void shouldUpdateStockItem() {
    var unitPrice = new BigDecimal("92.75");
    var command = new UpdateStockItemCommand(1L, " Updated stock item ", unitPrice);
    var entity =
        StockItemJpaEntity.builder()
            .id(1L)
            .sku("TECFIL-PSL55-PART")
            .name("Original stock item")
            .stockItemType(StockItemType.PART)
            .stockItemMeasureUnit(StockItemMeasureUnit.UNIT)
            .build();
    var item = new StockItemPersistenceMapper().toDomain(entity);
    var updated = new StockItem();
    given(repository.findByIdForUpdate(1L)).willReturn(Optional.of(entity));
    given(persistenceMapper.toDomain(entity)).willReturn(item, updated);

    var result = service.update(command);

    assertThat(result).isSameAs(updated);
    assertThat(entity.getName()).isEqualTo("Updated stock item");
    assertThat(entity.getUnitPrice()).isEqualByComparingTo(unitPrice);
    InOrder order = inOrder(repository, persistenceMapper);
    order.verify(repository).findByIdForUpdate(1L);
    order.verify(persistenceMapper).toDomain(entity);
    order.verify(repository).flush();
    order.verify(persistenceMapper).toDomain(entity);
  }

  @Test
  @DisplayName("Should throw ResourceNotFoundException when the stock item to update does not exist")
  void shouldThrowWhenStockItemToUpdateDoesNotExist() {
    var command = new UpdateStockItemCommand(999L, "Updated stock item", BigDecimal.ZERO);
    given(repository.findByIdForUpdate(999L)).willReturn(Optional.empty());

    assertThatThrownBy(() -> service.update(command))
        .isInstanceOf(ResourceNotFoundException.class)
        .hasMessage("Stock item with ID 999 was not found.");
    then(repository).should(never()).flush();
    then(persistenceMapper).shouldHaveNoInteractions();
  }

  @Test
  @DisplayName("Should return true when SKU already exists in repository")
  void shouldReturnTrueWhenSkuExists() {
    // Given
    given(repository.existsBySku("TECFIL-PSL55-PART")).willReturn(true);

    // When
    boolean exists = service.existsBySku("TECFIL-PSL55-PART");

    // Then
    assertThat(exists).isTrue();
    then(repository).should().existsBySku("TECFIL-PSL55-PART");
  }

  @Test
  @DisplayName("Should return false when SKU does not exist in repository")
  void shouldReturnFalseWhenSkuDoesNotExist() {
    // Given
    given(repository.existsBySku("BOSCH-F026407222-SUPPLY")).willReturn(false);

    // When
    boolean exists = service.existsBySku("BOSCH-F026407222-SUPPLY");

    // Then
    assertThat(exists).isFalse();
    then(repository).should().existsBySku("BOSCH-F026407222-SUPPLY");
  }
}
