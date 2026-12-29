package br.com.xpto.stock.unit.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import br.com.xpto.stock.domain.StockItem;
import br.com.xpto.stock.domain.StockItemMeasureUnit;
import br.com.xpto.stock.domain.StockItemType;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

@DisplayName("StockItem - Unit Tests")
class StockItemTest {

  private static final LocalDateTime FIXED_TIME = LocalDateTime.of(2026, 12, 19, 18, 0, 0);

  @ParameterizedTest
  @ValueSource(strings = {"0.00", "9999999999.99"})
  @DisplayName("Should update stock item details at the supported price limits")
  void shouldUpdateStockItemDetails(String price) {
    var item =
        StockItem.createNew(
            "TECFIL-PSL55-PART",
            "Original stock item",
            StockItemType.PART,
            StockItemMeasureUnit.UNIT,
            BigDecimal.ONE,
            BigDecimal.TEN,
            FIXED_TIME);
    var name = "A".repeat(255);

    item.updateDetails(name, new BigDecimal(price));

    assertThat(item.name()).isEqualTo(name);
    assertThat(item.unitPrice()).isEqualByComparingTo(price);
  }

  @ParameterizedTest
  @NullSource
  @ValueSource(strings = {"-0.01", "10000000000.00", "0.001"})
  @DisplayName("Should preserve stock item details when the new price is invalid")
  void shouldRejectInvalidUpdatePrice(String price) {
    var item =
        StockItem.createNew(
            "TECFIL-PSL55-PART",
            "Original stock item",
            StockItemType.PART,
            StockItemMeasureUnit.UNIT,
            BigDecimal.ONE,
            BigDecimal.TEN,
            FIXED_TIME);
    var unitPrice = price == null ? null : new BigDecimal(price);

    assertThatThrownBy(() -> item.updateDetails("Updated stock item", unitPrice))
        .isInstanceOfAny(IllegalArgumentException.class, NullPointerException.class);
    assertThat(item.name()).isEqualTo("Original stock item");
    assertThat(item.unitPrice()).isEqualByComparingTo(BigDecimal.TEN);
  }

  @Test
  @DisplayName("Should support default constructor with all fields initialized to null")
  void shouldSupportDefaultConstructor() {
    // Given / When
    StockItem item = new StockItem();

    // Then
    assertThat(item).isNotNull();
    assertThat(item.id()).isNull();
    assertThat(item.sku()).isNull();
    assertThat(item.name()).isNull();
    assertThat(item.stockItemType()).isNull();
    assertThat(item.stockItemMeasureUnit()).isNull();
    assertThat(item.totalBalance()).isNull();
    assertThat(item.reservedBalance()).isNull();
    assertThat(item.unitPrice()).isNull();
    assertThat(item.createdAt()).isNull();
    assertThat(item.updatedAt()).isNull();
  }

  @Test
  @DisplayName("Should create stock item with constructor, trim fields, and expose all getters")
  void shouldCreateStockItemWithConstructorAndExposeAllGetters() {
    // Given
    LocalDateTime updated = FIXED_TIME.plusHours(1);

    // When
    StockItem item =
        new StockItem(
            10L,
            "  TECFIL-PSL55-PART  ",
            "  Filtro de óleo  ",
            StockItemType.PART,
            StockItemMeasureUnit.UNIT,
            new BigDecimal("10.000"),
            new BigDecimal("2.500"),
            new BigDecimal("45.90"),
            FIXED_TIME,
            updated);

    // Then
    assertThat(item.id()).isEqualTo(10L);
    assertThat(item.sku()).isEqualTo("TECFIL-PSL55-PART");
    assertThat(item.name()).isEqualTo("Filtro de óleo");
    assertThat(item.stockItemType()).isEqualTo(StockItemType.PART);
    assertThat(item.stockItemMeasureUnit()).isEqualTo(StockItemMeasureUnit.UNIT);
    assertThat(item.totalBalance()).isEqualByComparingTo("10.000");
    assertThat(item.reservedBalance()).isEqualByComparingTo("2.500");
    assertThat(item.unitPrice()).isEqualByComparingTo("45.90");
    assertThat(item.createdAt()).isEqualTo(FIXED_TIME);
    assertThat(item.updatedAt()).isEqualTo(updated);
    assertThat(item.availableBalance()).isEqualByComparingTo("7.500");
  }

  @Test
  @DisplayName("Should build stock item using all builder methods")
  void shouldBuildStockItemUsingAllBuilderMethods() {
    // Given
    LocalDateTime updated = FIXED_TIME.plusMinutes(30);

    // When
    StockItem item =
        new StockItem.Builder()
            .id(99L)
            .sku("BOSCH-F026407222-SUPPLY")
            .name("Graxa industrial")
            .stockItemType(StockItemType.SUPPLY)
            .stockItemMeasureUnit(StockItemMeasureUnit.KG)
            .totalBalance(new BigDecimal("50.000"))
            .reservedBalance(new BigDecimal("10.000"))
            .unitPrice(new BigDecimal("80.00"))
            .createdAt(FIXED_TIME)
            .updatedAt(updated)
            .build();

    // Then
    assertThat(item.id()).isEqualTo(99L);
    assertThat(item.sku()).isEqualTo("BOSCH-F026407222-SUPPLY");
    assertThat(item.name()).isEqualTo("Graxa industrial");
    assertThat(item.stockItemType()).isEqualTo(StockItemType.SUPPLY);
    assertThat(item.stockItemMeasureUnit()).isEqualTo(StockItemMeasureUnit.KG);
    assertThat(item.totalBalance()).isEqualByComparingTo("50.000");
    assertThat(item.reservedBalance()).isEqualByComparingTo("10.000");
    assertThat(item.unitPrice()).isEqualByComparingTo("80.00");
    assertThat(item.createdAt()).isEqualTo(FIXED_TIME);
    assertThat(item.updatedAt()).isEqualTo(updated);
    assertThat(item.availableBalance()).isEqualByComparingTo("40.000");
  }

  @Test
  @DisplayName("Should create new stock item with zero reserved balance and matching timestamps")
  void shouldCreateNewStockItemWithZeroReservedBalanceAndMatchingTimestamps() {
    // Given / When
    StockItem item =
        StockItem.createNew(
            "TECFIL-PSL55-PART",
            "Filtro de óleo",
            StockItemType.PART,
            StockItemMeasureUnit.UNIT,
            new BigDecimal("25.500"),
            new BigDecimal("120.00"),
            FIXED_TIME);

    // Then
    assertThat(item.id()).isNull();
    assertThat(item.sku()).isEqualTo("TECFIL-PSL55-PART");
    assertThat(item.name()).isEqualTo("Filtro de óleo");
    assertThat(item.reservedBalance()).isEqualByComparingTo(BigDecimal.ZERO);
    assertThat(item.availableBalance()).isEqualByComparingTo("25.500");
    assertThat(item.createdAt()).isEqualTo(FIXED_TIME);
    assertThat(item.updatedAt()).isEqualTo(FIXED_TIME);
  }

  @Test
  @DisplayName("Should throw NullPointerException when createdAt is null in createNew")
  void shouldThrowWhenCreatedAtIsNullInCreateNew() {
    // Given / When / Then
    assertThatThrownBy(() ->
            StockItem.createNew(
                "TECFIL-PSL55-PART",
                "Filtro de óleo",
                StockItemType.PART,
                StockItemMeasureUnit.UNIT,
                BigDecimal.TEN,
                BigDecimal.ONE,
                null))
        .isInstanceOf(NullPointerException.class)
        .hasMessage("createdAt is required");
  }

  @ParameterizedTest
  @NullAndEmptySource
  @ValueSource(strings = {"   ", "\t\n"})
  @DisplayName("Should throw IllegalArgumentException when name is null or blank")
  void shouldThrowWhenNameIsNullOrBlank(String invalidName) {
    // Given / When / Then
    assertThatThrownBy(() ->
            new StockItem(
                null,
                "TECFIL-PSL55-PART",
                invalidName,
                StockItemType.PART,
                StockItemMeasureUnit.UNIT,
                BigDecimal.TEN,
                BigDecimal.ZERO,
                BigDecimal.ONE,
                FIXED_TIME,
                FIXED_TIME))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessage("name must not be blank");
  }

  @Test
  @DisplayName("Should throw NullPointerException when stockItemType is null")
  void shouldThrowWhenStockItemTypeIsNull() {
    // Given / When / Then
    assertThatThrownBy(() ->
            new StockItem(
                null,
                "TECFIL-PSL55-PART",
                "Filtro de óleo",
                null,
                StockItemMeasureUnit.UNIT,
                BigDecimal.TEN,
                BigDecimal.ZERO,
                BigDecimal.ONE,
                FIXED_TIME,
                FIXED_TIME))
        .isInstanceOf(NullPointerException.class)
        .hasMessage("stockItemType is required");
  }

  @Test
  @DisplayName("Should throw NullPointerException when stockItemMeasureUnit is null")
  void shouldThrowWhenStockItemMeasureUnitIsNull() {
    // Given / When / Then
    assertThatThrownBy(() ->
            new StockItem(
                null,
                "TECFIL-PSL55-PART",
                "Filtro de óleo",
                StockItemType.PART,
                null,
                BigDecimal.TEN,
                BigDecimal.ZERO,
                BigDecimal.ONE,
                FIXED_TIME,
                FIXED_TIME))
        .isInstanceOf(NullPointerException.class)
        .hasMessage("stockItemMeasureUnit is required");
  }

  @Test
  @DisplayName("Should throw NullPointerException when BigDecimal fields are null")
  void shouldThrowWhenBigDecimalFieldsAreNull() {
    // Given / When / Then
    assertThatThrownBy(() ->
            new StockItem(
                null,
                "TECFIL-PSL55-PART",
                "Filtro",
                StockItemType.PART,
                StockItemMeasureUnit.UNIT,
                null,
                BigDecimal.ZERO,
                BigDecimal.ONE,
                FIXED_TIME,
                FIXED_TIME))
        .isInstanceOf(NullPointerException.class)
        .hasMessage("totalBalance is required");

    assertThatThrownBy(() ->
            new StockItem(
                null,
                "TECFIL-PSL55-PART",
                "Filtro",
                StockItemType.PART,
                StockItemMeasureUnit.UNIT,
                BigDecimal.TEN,
                null,
                BigDecimal.ONE,
                FIXED_TIME,
                FIXED_TIME))
        .isInstanceOf(NullPointerException.class)
        .hasMessage("reservedBalance is required");

    assertThatThrownBy(() ->
            new StockItem(
                null,
                "TECFIL-PSL55-PART",
                "Filtro",
                StockItemType.PART,
                StockItemMeasureUnit.UNIT,
                BigDecimal.TEN,
                BigDecimal.ZERO,
                null,
                FIXED_TIME,
                FIXED_TIME))
        .isInstanceOf(NullPointerException.class)
        .hasMessage("unitPrice is required");
  }

  @Test
  @DisplayName("Should throw IllegalArgumentException when BigDecimal fields are negative")
  void shouldThrowWhenBigDecimalFieldsAreNegative() {
    // Given / When / Then
    assertThatThrownBy(() ->
            new StockItem(
                null,
                "TECFIL-PSL55-PART",
                "Filtro",
                StockItemType.PART,
                StockItemMeasureUnit.UNIT,
                new BigDecimal("-0.001"),
                BigDecimal.ZERO,
                BigDecimal.ONE,
                FIXED_TIME,
                FIXED_TIME))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessage("totalBalance must be non-negative");

    assertThatThrownBy(() ->
            new StockItem(
                null,
                "TECFIL-PSL55-PART",
                "Filtro",
                StockItemType.PART,
                StockItemMeasureUnit.UNIT,
                BigDecimal.TEN,
                new BigDecimal("-1"),
                BigDecimal.ONE,
                FIXED_TIME,
                FIXED_TIME))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessage("reservedBalance must be non-negative");

    assertThatThrownBy(() ->
            new StockItem(
                null,
                "TECFIL-PSL55-PART",
                "Filtro",
                StockItemType.PART,
                StockItemMeasureUnit.UNIT,
                BigDecimal.TEN,
                BigDecimal.ZERO,
                new BigDecimal("-0.01"),
                FIXED_TIME,
                FIXED_TIME))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessage("unitPrice must be non-negative");
  }

  @Test
  @DisplayName("Should throw IllegalArgumentException when reservedBalance exceeds totalBalance")
  void shouldThrowWhenReservedBalanceExceedsTotalBalance() {
    // Given / When / Then
    assertThatThrownBy(() ->
            new StockItem(
                null,
                "TECFIL-PSL55-PART",
                "Filtro de óleo",
                StockItemType.PART,
                StockItemMeasureUnit.UNIT,
                new BigDecimal("5.000"),
                new BigDecimal("5.001"),
                BigDecimal.TEN,
                FIXED_TIME,
                FIXED_TIME))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessage("reservedBalance cannot exceed totalBalance");
  }

  @Test
  @DisplayName("Should delegate SKU validation to SkuValidator")
  void shouldDelegateSkuValidationToSkuValidator() {
    // Given / When / Then
    assertThatThrownBy(() ->
            new StockItem(
                null,
                "INVALID-SKU",
                "Filtro de óleo",
                StockItemType.PART,
                StockItemMeasureUnit.UNIT,
                BigDecimal.TEN,
                BigDecimal.ZERO,
                BigDecimal.ONE,
                FIXED_TIME,
                FIXED_TIME))
        .isInstanceOf(IllegalArgumentException.class);
  }
}
