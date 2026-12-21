package br.com.xpto.stock.unit.persistence;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import br.com.xpto.stock.domain.StockItemMeasureUnit;
import br.com.xpto.stock.domain.StockItemType;
import br.com.xpto.stock.persistence.StockItemJpaEntity;
import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

@DisplayName("StockItemJpaEntity - Unit Tests")
class StockItemJpaEntityTest {

  private static final LocalDateTime CREATED_AT = LocalDateTime.of(2026, 12, 19, 18, 0, 0);
  private static final LocalDateTime UPDATED_AT = LocalDateTime.of(2026, 12, 19, 18, 30, 0);

  private static void invokeLifecycle(StockItemJpaEntity entity, String methodName) {
    try {
      Method method = StockItemJpaEntity.class.getDeclaredMethod(methodName);
      method.setAccessible(true);
      method.invoke(entity);
    } catch (ReflectiveOperationException ex) {
      throw new IllegalStateException("Failed to invoke lifecycle method: " + methodName, ex);
    }
  }

  @Test
  @DisplayName("Should support default constructor with all fields initialized to null")
  void shouldSupportDefaultConstructorWithNullFields() {
    // Given / When
    StockItemJpaEntity entity = new StockItemJpaEntity();

    // Then
    assertThat(entity).isNotNull();
    assertThat(entity.getId()).isNull();
    assertThat(entity.getSku()).isNull();
    assertThat(entity.getName()).isNull();
    assertThat(entity.getStockItemType()).isNull();
    assertThat(entity.getStockItemMeasureUnit()).isNull();
    assertThat(entity.getTotalBalance()).isNull();
    assertThat(entity.getReservedBalance()).isNull();
    assertThat(entity.getUnitPrice()).isNull();
    assertThat(entity.getCreatedAt()).isNull();
    assertThat(entity.getUpdatedAt()).isNull();
  }

  @Test
  @DisplayName("Should create entity with constructor, trim fields, and expose all getters")
  void shouldCreateEntityWithConstructorAndTrimFields() {
    // Given / When
    StockItemJpaEntity entity =
        new StockItemJpaEntity(
            1L,
            "  TECFIL-PSL55-PART  ",
            "  Engine oil filter  ",
            StockItemType.PART,
            StockItemMeasureUnit.UNIT,
            new BigDecimal("30.000"),
            new BigDecimal("5.000"),
            new BigDecimal("48.90"),
            CREATED_AT,
            UPDATED_AT);

    // Then
    assertThat(entity.getId()).isEqualTo(1L);
    assertThat(entity.getSku()).isEqualTo("TECFIL-PSL55-PART");
    assertThat(entity.getName()).isEqualTo("Engine oil filter");
    assertThat(entity.getStockItemType()).isEqualTo(StockItemType.PART);
    assertThat(entity.getStockItemMeasureUnit()).isEqualTo(StockItemMeasureUnit.UNIT);
    assertThat(entity.getTotalBalance()).isEqualByComparingTo("30.000");
    assertThat(entity.getReservedBalance()).isEqualByComparingTo("5.000");
    assertThat(entity.getUnitPrice()).isEqualByComparingTo("48.90");
    assertThat(entity.getCreatedAt()).isEqualTo(CREATED_AT);
    assertThat(entity.getUpdatedAt()).isEqualTo(UPDATED_AT);
  }

  @Test
  @DisplayName("Should build entity using all builder methods")
  void shouldBuildEntityUsingAllBuilderMethods() {
    // Given / When
    StockItemJpaEntity entity =
        StockItemJpaEntity.builder()
            .id(2L)
            .sku("CASTROL-5W30A5-SUPPLY")
            .name("Synthetic oil 5W-30")
            .stockItemType(StockItemType.SUPPLY)
            .stockItemMeasureUnit(StockItemMeasureUnit.L)
            .totalBalance(new BigDecimal("120.000"))
            .reservedBalance(new BigDecimal("120.000"))
            .unitPrice(new BigDecimal("58.00"))
            .createdAt(CREATED_AT)
            .updatedAt(UPDATED_AT)
            .build();

    // Then
    assertThat(entity.getId()).isEqualTo(2L);
    assertThat(entity.getSku()).isEqualTo("CASTROL-5W30A5-SUPPLY");
    assertThat(entity.getName()).isEqualTo("Synthetic oil 5W-30");
    assertThat(entity.getStockItemType()).isEqualTo(StockItemType.SUPPLY);
    assertThat(entity.getStockItemMeasureUnit()).isEqualTo(StockItemMeasureUnit.L);
    assertThat(entity.getTotalBalance()).isEqualByComparingTo("120.000");
    assertThat(entity.getReservedBalance()).isEqualByComparingTo("120.000");
    assertThat(entity.getUnitPrice()).isEqualByComparingTo("58.00");
    assertThat(entity.getCreatedAt()).isEqualTo(CREATED_AT);
    assertThat(entity.getUpdatedAt()).isEqualTo(UPDATED_AT);
  }

  @Test
  @DisplayName("Should throw IllegalArgumentException when SKU is invalid")
  void shouldThrowWhenSkuIsInvalid() {
    // Given / When / Then
    assertThatThrownBy(() ->
            new StockItemJpaEntity(
                null,
                "INVALID",
                "Engine oil filter",
                StockItemType.PART,
                StockItemMeasureUnit.UNIT,
                BigDecimal.TEN,
                BigDecimal.ZERO,
                BigDecimal.ONE,
                CREATED_AT,
                UPDATED_AT))
        .isInstanceOf(IllegalArgumentException.class);
  }

  @ParameterizedTest
  @NullAndEmptySource
  @ValueSource(strings = {"   ", "\t"})
  @DisplayName("Should throw IllegalArgumentException when name is null or blank")
  void shouldThrowWhenNameIsNullOrBlank(String invalidName) {
    // Given / When / Then
    assertThatThrownBy(() ->
            new StockItemJpaEntity(
                null,
                "TECFIL-PSL55-PART",
                invalidName,
                StockItemType.PART,
                StockItemMeasureUnit.UNIT,
                BigDecimal.TEN,
                BigDecimal.ZERO,
                BigDecimal.ONE,
                CREATED_AT,
                UPDATED_AT))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessage("name must not be blank");
  }

  @Test
  @DisplayName("Should throw NullPointerException when enum fields are null")
  void shouldThrowWhenEnumsAreNull() {
    // Given / When / Then
    assertThatThrownBy(() ->
            new StockItemJpaEntity(
                null,
                "TECFIL-PSL55-PART",
                "Engine oil filter",
                null,
                StockItemMeasureUnit.UNIT,
                BigDecimal.TEN,
                BigDecimal.ZERO,
                BigDecimal.ONE,
                CREATED_AT,
                UPDATED_AT))
        .isInstanceOf(NullPointerException.class)
        .hasMessage("itemType must not be null");

    assertThatThrownBy(() ->
            new StockItemJpaEntity(
                null,
                "TECFIL-PSL55-PART",
                "Engine oil filter",
                StockItemType.PART,
                null,
                BigDecimal.TEN,
                BigDecimal.ZERO,
                BigDecimal.ONE,
                CREATED_AT,
                UPDATED_AT))
        .isInstanceOf(NullPointerException.class)
        .hasMessage("measureUnit must not be null");
  }

  @Test
  @DisplayName("Should throw NullPointerException when balances or unit price are null")
  void shouldThrowWhenBalancesOrPriceAreNull() {
    // Given / When / Then
    assertThatThrownBy(() ->
            new StockItemJpaEntity(
                null,
                "TECFIL-PSL55-PART",
                "Filter",
                StockItemType.PART,
                StockItemMeasureUnit.UNIT,
                null,
                BigDecimal.ZERO,
                BigDecimal.ONE,
                CREATED_AT,
                UPDATED_AT))
        .isInstanceOf(NullPointerException.class)
        .hasMessage("totalBalance must not be null");

    assertThatThrownBy(() ->
            new StockItemJpaEntity(
                null,
                "TECFIL-PSL55-PART",
                "Filter",
                StockItemType.PART,
                StockItemMeasureUnit.UNIT,
                BigDecimal.TEN,
                null,
                BigDecimal.ONE,
                CREATED_AT,
                UPDATED_AT))
        .isInstanceOf(NullPointerException.class)
        .hasMessage("reservedBalance must not be null");

    assertThatThrownBy(() ->
            new StockItemJpaEntity(
                null,
                "TECFIL-PSL55-PART",
                "Filter",
                StockItemType.PART,
                StockItemMeasureUnit.UNIT,
                BigDecimal.TEN,
                BigDecimal.ZERO,
                null,
                CREATED_AT,
                UPDATED_AT))
        .isInstanceOf(NullPointerException.class)
        .hasMessage("unitPrice must not be null");
  }

  @Test
  @DisplayName("Should throw IllegalArgumentException when balances or unit price are negative")
  void shouldThrowWhenBalancesOrPriceAreNegative() {
    // Given / When / Then
    assertThatThrownBy(() ->
            new StockItemJpaEntity(
                null,
                "TECFIL-PSL55-PART",
                "Filter",
                StockItemType.PART,
                StockItemMeasureUnit.UNIT,
                new BigDecimal("-0.001"),
                BigDecimal.ZERO,
                BigDecimal.ONE,
                CREATED_AT,
                UPDATED_AT))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessage("totalBalance must be >= 0");

    assertThatThrownBy(() ->
            new StockItemJpaEntity(
                null,
                "TECFIL-PSL55-PART",
                "Filter",
                StockItemType.PART,
                StockItemMeasureUnit.UNIT,
                BigDecimal.TEN,
                new BigDecimal("-1"),
                BigDecimal.ONE,
                CREATED_AT,
                UPDATED_AT))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessage("reservedBalance must be >= 0");

    assertThatThrownBy(() ->
            new StockItemJpaEntity(
                null,
                "TECFIL-PSL55-PART",
                "Filter",
                StockItemType.PART,
                StockItemMeasureUnit.UNIT,
                BigDecimal.TEN,
                BigDecimal.ZERO,
                new BigDecimal("-0.01"),
                CREATED_AT,
                UPDATED_AT))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessage("unitPrice must be >= 0");
  }

  @Test
  @DisplayName("Should throw IllegalArgumentException when reserved balance exceeds total balance")
  void shouldThrowWhenReservedBalanceExceedsTotalBalance() {
    // Given / When / Then
    assertThatThrownBy(() ->
            new StockItemJpaEntity(
                null,
                "TECFIL-PSL55-PART",
                "Filter",
                StockItemType.PART,
                StockItemMeasureUnit.UNIT,
                new BigDecimal("10.000"),
                new BigDecimal("10.001"),
                BigDecimal.ONE,
                CREATED_AT,
                UPDATED_AT))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessage("reservedBalance must not exceed totalBalance");
  }

  @Test
  @DisplayName("Should populate default timestamps and reserved balance on @PrePersist")
  void shouldPopulateDefaultsOnPrePersistWhenMissing() {
    // Given
    StockItemJpaEntity entity = new StockItemJpaEntity();

    // When
    invokeLifecycle(entity, "onCreate");

    // Then
    assertThat(entity.getCreatedAt()).isNotNull();
    assertThat(entity.getUpdatedAt()).isNotNull();
    assertThat(entity.getReservedBalance()).isEqualByComparingTo(BigDecimal.ZERO);
  }

  @Test
  @DisplayName("Should preserve existing createdAt and reservedBalance on @PrePersist")
  void shouldPreserveExistingCreatedAtAndReservedBalanceOnPrePersist() {
    // Given
    StockItemJpaEntity entity =
        new StockItemJpaEntity(
            null,
            "TECFIL-PSL55-PART",
            "Filter",
            StockItemType.PART,
            StockItemMeasureUnit.UNIT,
            new BigDecimal("10.000"),
            new BigDecimal("2.000"),
            BigDecimal.ONE,
            CREATED_AT,
            null);

    // When
    invokeLifecycle(entity, "onCreate");

    // Then
    assertThat(entity.getCreatedAt()).isEqualTo(CREATED_AT);
    assertThat(entity.getReservedBalance()).isEqualByComparingTo("2.000");
    assertThat(entity.getUpdatedAt()).isNotNull();
  }

  @Test
  @DisplayName("Should refresh updatedAt without altering createdAt on @PreUpdate")
  void shouldRefreshUpdatedAtOnPreUpdate() throws InterruptedException {
    // Given
    StockItemJpaEntity entity =
        new StockItemJpaEntity(
            1L,
            "TECFIL-PSL55-PART",
            "Filter",
            StockItemType.PART,
            StockItemMeasureUnit.UNIT,
            new BigDecimal("10.000"),
            BigDecimal.ZERO,
            BigDecimal.ONE,
            CREATED_AT,
            CREATED_AT);
    Thread.sleep(5);

    // When
    invokeLifecycle(entity, "onUpdate");

    // Then
    assertThat(entity.getCreatedAt()).isEqualTo(CREATED_AT);
    assertThat(entity.getUpdatedAt()).isNotNull().isAfterOrEqualTo(CREATED_AT);
  }
}
