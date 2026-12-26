package br.com.xpto.stock.unit.presentation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;

import br.com.xpto.shared.exception.DuplicatedResourceException;
import br.com.xpto.shared.exception.ResourceNotFoundException;
import br.com.xpto.shared.presentation.ApiResponse;
import br.com.xpto.stock.application.CreateStockItemCommand;
import br.com.xpto.stock.application.StockItemService;
import br.com.xpto.stock.domain.StockItem;
import br.com.xpto.stock.domain.StockItemMeasureUnit;
import br.com.xpto.stock.domain.StockItemType;
import br.com.xpto.stock.presentation.CreateStockItemRequest;
import br.com.xpto.stock.presentation.StockController;
import br.com.xpto.stock.presentation.StockItemMapper;
import br.com.xpto.stock.presentation.StockItemResponse;
import br.com.xpto.stock.presentation.StockPageResponse;
import java.math.BigDecimal;
import java.net.URI;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

@ExtendWith(MockitoExtension.class)
@DisplayName("StockController - Unit Tests")
class StockControllerTest {

  @Mock private StockItemService stockItemService;

  @Mock private StockItemMapper stockItemMapper;

  @InjectMocks private StockController controller;

  @Test
  @DisplayName("Should return 200 and a stock page with mapped items and pagination metadata")
  void shouldReturnStockPage(@Mock StockItemResponse expectedItem) {
    var item = new StockItem();
    var pageable = PageRequest.of(2, 5);
    given(stockItemService.listStockItems(2, 5))
        .willReturn(new PageImpl<>(List.of(item), pageable, 11));
    given(stockItemMapper.toResponse(item)).willReturn(expectedItem);

    var result = controller.listStockItems(2, 5);

    assertThat(result.getStatusCode()).isEqualTo(HttpStatus.OK);
    assertThat(result.getBody())
        .isEqualTo(ApiResponse.ok(new StockPageResponse(List.of(expectedItem), 2, 5, 11, 3)));
  }

  @Test
  @DisplayName("Should return 200 and the mapped stock item for an existing ID")
  void shouldReturnStockItemById(@Mock StockItemResponse expectedResponse) {
    var item = new StockItem();
    given(stockItemService.getStockItemById(1L)).willReturn(item);
    given(stockItemMapper.toResponse(item)).willReturn(expectedResponse);

    var result = controller.getStockItemById(1L);

    assertThat(result.getStatusCode()).isEqualTo(HttpStatus.OK);
    assertThat(result.getBody()).isEqualTo(ApiResponse.ok(expectedResponse));
  }

  @Test
  @DisplayName("Should propagate ResourceNotFoundException for an unknown stock item ID")
  void shouldPropagateNotFoundById() {
    var exception = new ResourceNotFoundException("Stock item with ID 999 was not found.");
    given(stockItemService.getStockItemById(999L)).willThrow(exception);

    assertThatThrownBy(() -> controller.getStockItemById(999L)).isSameAs(exception);
    then(stockItemMapper).shouldHaveNoInteractions();
  }

  @Test
  @DisplayName("Should return 200 and the mapped stock item for an existing SKU")
  void shouldReturnStockItemBySku(@Mock StockItemResponse expectedResponse) {
    var sku = "TECFIL-PSL55-PART";
    var item = new StockItem();
    given(stockItemService.getStockItemBySku(sku)).willReturn(item);
    given(stockItemMapper.toResponse(item)).willReturn(expectedResponse);

    var result = controller.getStockItemBySku(sku);

    assertThat(result.getStatusCode()).isEqualTo(HttpStatus.OK);
    assertThat(result.getBody()).isEqualTo(ApiResponse.ok(expectedResponse));
  }

  @Test
  @DisplayName("Should propagate ResourceNotFoundException for an unknown stock item SKU")
  void shouldPropagateNotFoundBySku() {
    var sku = "UNKNOWN-999-PART";
    var exception =
        new ResourceNotFoundException("Stock item with SKU UNKNOWN-999-PART was not found.");
    given(stockItemService.getStockItemBySku(sku)).willThrow(exception);

    assertThatThrownBy(() -> controller.getStockItemBySku(sku)).isSameAs(exception);
    then(stockItemMapper).shouldHaveNoInteractions();
  }

  @Test
  @DisplayName("Should create stock item and return 201 with Location header")
  void shouldCreateStockItemAndReturn201WithLocationHeader() {
    // Given
    CreateStockItemRequest request =
        new CreateStockItemRequest(
            "TECFIL-PSL55-PART",
            "Filtro de óleo do motor",
            "PART",
            "UNIT",
            new BigDecimal("30.000"),
            new BigDecimal("48.90"));

    CreateStockItemCommand command =
        new CreateStockItemCommand(
            "TECFIL-PSL55-PART",
            "Filtro de óleo do motor",
            StockItemType.PART,
            StockItemMeasureUnit.UNIT,
            new BigDecimal("30.000"),
            new BigDecimal("48.90"));

    LocalDateTime now = LocalDateTime.of(2026, 12, 19, 18, 0, 0);
    StockItem createdItem =
        new StockItem(
            10L,
            "TECFIL-PSL55-PART",
            "Filtro de óleo do motor",
            StockItemType.PART,
            StockItemMeasureUnit.UNIT,
            new BigDecimal("30.000"),
            BigDecimal.ZERO,
            new BigDecimal("48.90"),
            now,
            now);

    StockItemResponse expectedResponse =
        new StockItemResponse(
            10L,
            "TECFIL-PSL55-PART",
            "Filtro de óleo do motor",
            "PART",
            "UNIT",
            new BigDecimal("30.000"),
            BigDecimal.ZERO,
            new BigDecimal("30.000"),
            new BigDecimal("48.90"),
            now,
            now);

    given(stockItemService.existsBySku("TECFIL-PSL55-PART")).willReturn(false);
    given(stockItemMapper.toCommand(request)).willReturn(command);
    given(stockItemService.create(command)).willReturn(createdItem);
    given(stockItemMapper.toResponse(createdItem)).willReturn(expectedResponse);

    // When
    ResponseEntity<ApiResponse<StockItemResponse>> result = controller.create(request);

    // Then
    assertThat(result.getStatusCode()).isEqualTo(HttpStatus.CREATED);
    assertThat(result.getHeaders().getLocation()).isEqualTo(URI.create("/v1/stocks/10"));
    assertThat(result.getBody()).isNotNull();
    assertThat(result.getBody().error()).isNull();
    assertThat(result.getBody().data()).isSameAs(expectedResponse);

    InOrder order = inOrder(stockItemService, stockItemMapper);
    order.verify(stockItemService).existsBySku("TECFIL-PSL55-PART");
    order.verify(stockItemMapper).toCommand(request);
    order.verify(stockItemService).create(command);
    order.verify(stockItemMapper).toResponse(createdItem);
  }

  @Test
  @DisplayName("Should throw DuplicatedResourceException when SKU already exists")
  void shouldThrowDuplicatedResourceExceptionWhenSkuAlreadyExists() {
    // Given
    CreateStockItemRequest request =
        new CreateStockItemRequest(
            "TECFIL-PSL55-PART",
            "Filtro de óleo do motor",
            "PART",
            "UNIT",
            new BigDecimal("30.000"),
            new BigDecimal("48.90"));

    given(stockItemService.existsBySku("TECFIL-PSL55-PART")).willReturn(true);

    // When / Then
    assertThatThrownBy(() -> controller.create(request))
        .isInstanceOf(DuplicatedResourceException.class)
        .hasMessage("exists on database")
        .extracting(ex -> ((DuplicatedResourceException) ex).field())
        .isEqualTo("sku");

    then(stockItemMapper).should(never()).toCommand(any());
    then(stockItemService).should(never()).create(any());
    then(stockItemMapper).should(never()).toResponse(any());
  }
}
