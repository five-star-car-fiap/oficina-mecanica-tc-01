package br.com.xpto.stock.unit.persistence;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.xpto.stock.domain.StockItem;
import br.com.xpto.stock.domain.StockItemMeasureUnit;
import br.com.xpto.stock.domain.StockItemType;
import br.com.xpto.stock.persistence.StockItemJpaEntity;
import br.com.xpto.stock.persistence.StockItemPersistenceMapper;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("StockItemPersistenceMapper - Unit Tests")
class StockItemPersistenceMapperTest {

  private static final LocalDateTime CREATED_AT = LocalDateTime.of(2026, 12, 19, 18, 0, 0);
  private static final LocalDateTime UPDATED_AT = LocalDateTime.of(2026, 12, 19, 18, 30, 0);

  private StockItemPersistenceMapper mapper;

  @BeforeEach
  void setUp() {
    mapper = new StockItemPersistenceMapper();
  }

  @Test
  @DisplayName("Should map StockItem domain model to StockItemJpaEntity")
  void shouldMapDomainToJpaEntity() {
    // Given
    StockItem item =
        new StockItem(
            1L,
            "TECFIL-PSL55-PART",
            "Filtro de óleo do motor",
            StockItemType.PART,
            StockItemMeasureUnit.UNIT,
            new BigDecimal("30.000"),
            new BigDecimal("2.000"),
            new BigDecimal("48.90"),
            CREATED_AT,
            UPDATED_AT);

    // When
    StockItemJpaEntity entity = mapper.toEntity(item);

    // Then
    assertThat(entity.getId()).isEqualTo(1L);
    assertThat(entity.getSku()).isEqualTo("TECFIL-PSL55-PART");
    assertThat(entity.getName()).isEqualTo("Filtro de óleo do motor");
    assertThat(entity.getStockItemType()).isEqualTo(StockItemType.PART);
    assertThat(entity.getStockItemMeasureUnit()).isEqualTo(StockItemMeasureUnit.UNIT);
    assertThat(entity.getTotalBalance()).isEqualByComparingTo("30.000");
    assertThat(entity.getReservedBalance()).isEqualByComparingTo("2.000");
    assertThat(entity.getUnitPrice()).isEqualByComparingTo("48.90");
    assertThat(entity.getCreatedAt()).isEqualTo(CREATED_AT);
    assertThat(entity.getUpdatedAt()).isEqualTo(UPDATED_AT);
  }

  @Test
  @DisplayName("Should map StockItemJpaEntity to StockItem domain model")
  void shouldMapJpaEntityToDomain() {
    // Given
    StockItemJpaEntity entity =
        StockItemJpaEntity.builder()
            .id(2L)
            .sku("CASTROL-5W30A5-SUPPLY")
            .name("Óleo lubrificante sintético 5W-30")
            .stockItemType(StockItemType.SUPPLY)
            .stockItemMeasureUnit(StockItemMeasureUnit.L)
            .totalBalance(new BigDecimal("120.000"))
            .reservedBalance(new BigDecimal("12.000"))
            .unitPrice(new BigDecimal("58.00"))
            .createdAt(CREATED_AT)
            .updatedAt(UPDATED_AT)
            .build();

    // When
    StockItem domain = mapper.toDomain(entity);

    // Then
    assertThat(domain.id()).isEqualTo(2L);
    assertThat(domain.sku()).isEqualTo("CASTROL-5W30A5-SUPPLY");
    assertThat(domain.name()).isEqualTo("Óleo lubrificante sintético 5W-30");
    assertThat(domain.stockItemType()).isEqualTo(StockItemType.SUPPLY);
    assertThat(domain.stockItemMeasureUnit()).isEqualTo(StockItemMeasureUnit.L);
    assertThat(domain.totalBalance()).isEqualByComparingTo("120.000");
    assertThat(domain.reservedBalance()).isEqualByComparingTo("12.000");
    assertThat(domain.availableBalance()).isEqualByComparingTo("108.000");
    assertThat(domain.unitPrice()).isEqualByComparingTo("58.00");
    assertThat(domain.createdAt()).isEqualTo(CREATED_AT);
    assertThat(domain.updatedAt()).isEqualTo(UPDATED_AT);
  }

  @Test
  @DisplayName("Should preserve null updatedAt when mapping entity to domain")
  void shouldPreserveNullUpdatedAtWhenMappingToDomain() {
    // Given
    StockItemJpaEntity entity =
        StockItemJpaEntity.builder()
            .id(3L)
            .sku("NGK-BKR6E-PART")
            .name("Vela de ignição")
            .stockItemType(StockItemType.PART)
            .stockItemMeasureUnit(StockItemMeasureUnit.UNIT)
            .totalBalance(new BigDecimal("40.000"))
            .reservedBalance(BigDecimal.ZERO)
            .unitPrice(new BigDecimal("36.00"))
            .createdAt(CREATED_AT)
            .updatedAt(null)
            .build();

    // When
    StockItem domain = mapper.toDomain(entity);

    // Then
    assertThat(domain.updatedAt()).isNull();
    assertThat(domain.availableBalance()).isEqualByComparingTo("40.000");
  }

  @Test
  @DisplayName("Should preserve all fields across domain-to-entity-to-domain round trip")
  void shouldRoundTripDomainThroughJpaEntity() {
    // Given
    StockItem original =
        StockItem.createNew(
            "BOSCH-F026407222-SUPPLY",
            "Graxa industrial",
            StockItemType.SUPPLY,
            StockItemMeasureUnit.KG,
            new BigDecimal("25.500"),
            new BigDecimal("120.00"),
            CREATED_AT);

    // When
    StockItem roundTripped = mapper.toDomain(mapper.toEntity(original));

    // Then
    assertThat(roundTripped.id()).isEqualTo(original.id());
    assertThat(roundTripped.sku()).isEqualTo(original.sku());
    assertThat(roundTripped.name()).isEqualTo(original.name());
    assertThat(roundTripped.stockItemType()).isEqualTo(original.stockItemType());
    assertThat(roundTripped.stockItemMeasureUnit()).isEqualTo(original.stockItemMeasureUnit());
    assertThat(roundTripped.totalBalance()).isEqualByComparingTo(original.totalBalance());
    assertThat(roundTripped.reservedBalance()).isEqualByComparingTo(original.reservedBalance());
    assertThat(roundTripped.availableBalance()).isEqualByComparingTo(original.availableBalance());
    assertThat(roundTripped.unitPrice()).isEqualByComparingTo(original.unitPrice());
    assertThat(roundTripped.createdAt()).isEqualTo(original.createdAt());
    assertThat(roundTripped.updatedAt()).isEqualTo(original.updatedAt());
  }
}
