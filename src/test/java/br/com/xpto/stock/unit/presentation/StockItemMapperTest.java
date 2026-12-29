package br.com.xpto.stock.unit.presentation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import br.com.xpto.stock.application.CreateStockItemCommand;
import br.com.xpto.stock.application.UpdateStockItemCommand;
import br.com.xpto.stock.domain.StockItem;
import br.com.xpto.stock.domain.StockItemMeasureUnit;
import br.com.xpto.stock.domain.StockItemType;
import br.com.xpto.stock.presentation.CreateStockItemRequest;
import br.com.xpto.stock.presentation.StockItemMapper;
import br.com.xpto.stock.presentation.StockItemResponse;
import br.com.xpto.stock.presentation.StockPageResponse;
import br.com.xpto.stock.presentation.UpdateStockItemRequest;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

@DisplayName("StockItemMapper - Unit Tests")
class StockItemMapperTest {

  private StockItemMapper mapper;

  @BeforeEach
  void setUp() {
    mapper = new StockItemMapper();
  }

  @Test
  @DisplayName("Should map CreateStockItemRequest to command and normalize enum values")
  void shouldMapRequestToCommandAndNormalizeEnums() {
    // Given
    CreateStockItemRequest request =
        new CreateStockItemRequest(
            "TECFIL-PSL55-PART",
            "Engine oil filter",
            "  part ",
            " unit ",
            new BigDecimal("30.000"),
            new BigDecimal("48.90"));

    // When
    CreateStockItemCommand command = mapper.toCommand(request);

    // Then
    assertThat(command.sku()).isEqualTo("TECFIL-PSL55-PART");
    assertThat(command.name()).isEqualTo("Engine oil filter");
    assertThat(command.stockItemType()).isEqualTo(StockItemType.PART);
    assertThat(command.stockItemMeasureUnit()).isEqualTo(StockItemMeasureUnit.UNIT);
    assertThat(command.totalBalance()).isEqualByComparingTo("30.000");
    assertThat(command.unitPrice()).isEqualByComparingTo("48.90");
  }

  @Test
  @DisplayName("Should map the ID and update request to a stock item update command")
  void shouldMapUpdateRequestToCommand() {
    var request = new UpdateStockItemRequest("Updated stock item", new BigDecimal("92.75"));

    var command = mapper.toCommand(1L, request);

    assertThat(command).isEqualTo(new UpdateStockItemCommand(1L, request.name(), request.unitPrice()));
  }

  @ParameterizedTest
  @NullAndEmptySource
  @ValueSource(strings = {"   ", "\t"})
  @DisplayName("Should throw IllegalArgumentException when stockItemType is null or blank")
  void shouldThrowWhenStockItemTypeIsNullOrBlank(String invalidType) {
    // Given
    CreateStockItemRequest request =
        new CreateStockItemRequest(
            "TECFIL-PSL55-PART",
            "Engine oil filter",
            invalidType,
            "UNIT",
            BigDecimal.TEN,
            BigDecimal.ONE);

    // When / Then
    assertThatThrownBy(() -> mapper.toCommand(request))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessage("stockItemType is required");
  }

  @Test
  @DisplayName("Should throw IllegalArgumentException when stockItemType is invalid")
  void shouldThrowWhenStockItemTypeIsInvalid() {
    // Given
    CreateStockItemRequest request =
        new CreateStockItemRequest(
            "TECFIL-PSL55-PART",
            "Engine oil filter",
            "SERVICE",
            "UNIT",
            BigDecimal.TEN,
            BigDecimal.ONE);

    // When / Then
    assertThatThrownBy(() -> mapper.toCommand(request))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessage("Invalid stockItemType: SERVICE");
  }

  @ParameterizedTest
  @NullAndEmptySource
  @ValueSource(strings = {"   ", "\t"})
  @DisplayName("Should throw IllegalArgumentException when stockItemMeasureUnit is null or blank")
  void shouldThrowWhenStockItemMeasureUnitIsNullOrBlank(String invalidUnit) {
    // Given
    CreateStockItemRequest request =
        new CreateStockItemRequest(
            "TECFIL-PSL55-PART",
            "Engine oil filter",
            "PART",
            invalidUnit,
            BigDecimal.TEN,
            BigDecimal.ONE);

    // When / Then
    assertThatThrownBy(() -> mapper.toCommand(request))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessage("stockItemMeasureUnit is required");
  }

  @Test
  @DisplayName("Should throw IllegalArgumentException when stockItemMeasureUnit is invalid")
  void shouldThrowWhenStockItemMeasureUnitIsInvalid() {
    // Given
    CreateStockItemRequest request =
        new CreateStockItemRequest(
            "TECFIL-PSL55-PART",
            "Engine oil filter",
            "PART",
            "BOX",
            BigDecimal.TEN,
            BigDecimal.ONE);

    // When / Then
    assertThatThrownBy(() -> mapper.toCommand(request))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessage("Invalid stockItemMeasureUnit: BOX");
  }

  @Test
  @DisplayName("Should map StockItem to StockItemResponse including available balance")
  void shouldMapStockItemToResponseIncludingAvailableBalance() {
    // Given
    LocalDateTime createdAt = LocalDateTime.of(2026, 12, 19, 18, 0, 0);
    LocalDateTime updatedAt = createdAt.plusHours(2);

    StockItem item =
        new StockItem(
            1L,
            "TECFIL-PSL55-PART",
            "Engine oil filter",
            StockItemType.PART,
            StockItemMeasureUnit.UNIT,
            new BigDecimal("30.000"),
            new BigDecimal("5.000"),
            new BigDecimal("48.90"),
            createdAt,
            updatedAt);

    // When
    StockItemResponse response = mapper.toResponse(item);

    // Then
    assertThat(response.id()).isEqualTo(1L);
    assertThat(response.name()).isEqualTo("Engine oil filter");
    assertThat(response.stockItemType()).isEqualTo("PART");
    assertThat(response.stockItemMeasureUnit()).isEqualTo("UNIT");
    assertThat(response.totalBalance()).isEqualByComparingTo("30.000");
    assertThat(response.reservedBalance()).isEqualByComparingTo("5.000");
    assertThat(response.availableBalance()).isEqualByComparingTo("25.000");
    assertThat(response.unitPrice()).isEqualByComparingTo("48.90");
    assertThat(response.createdAt()).isEqualTo(createdAt);
    assertThat(response.updatedAt()).isEqualTo(updatedAt);
  }

  @Test
  @DisplayName("Should map stock page content in order and preserve pagination metadata")
  void shouldMapStockPageToResponse() {
    var first =
        new StockItem.Builder()
            .id(11L)
            .sku("TECFIL-PSL55-PART")
            .name("Engine oil filter")
            .stockItemType(StockItemType.PART)
            .stockItemMeasureUnit(StockItemMeasureUnit.UNIT)
            .build();
    var second =
        new StockItem.Builder()
            .id(12L)
            .sku("TECFIL-ARL6071-PART")
            .name("Engine air filter")
            .stockItemType(StockItemType.PART)
            .stockItemMeasureUnit(StockItemMeasureUnit.UNIT)
            .build();
    var page = new PageImpl<>(List.of(first, second), PageRequest.of(2, 5), 12);

    var response = mapper.toPageResponse(page);

    assertThat(response)
        .isEqualTo(new StockPageResponse(
            List.of(mapper.toResponse(first), mapper.toResponse(second)), 2, 5, 12, 3));
  }

  @Test
  @DisplayName("Should preserve pagination metadata for an empty stock page")
  void shouldMapEmptyStockPageToResponse() {
    var page = new PageImpl<StockItem>(List.of(), PageRequest.of(3, 5), 12);

    var response = mapper.toPageResponse(page);

    assertThat(response).isEqualTo(new StockPageResponse(List.of(), 3, 5, 12, 3));
  }
}
