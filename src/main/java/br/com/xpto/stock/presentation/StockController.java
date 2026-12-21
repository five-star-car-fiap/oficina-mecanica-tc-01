package br.com.xpto.stock.presentation;

import br.com.xpto.shared.exception.DuplicatedResourceException;
import br.com.xpto.shared.presentation.ApiResponse;
import br.com.xpto.stock.application.CreateStockItemCommand;
import br.com.xpto.stock.application.StockItemService;
import br.com.xpto.stock.domain.StockItem;
import jakarta.validation.Valid;
import java.net.URI;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/v1/stocks")
public class StockController {
  private final StockItemService stockItemService;
  private final StockItemMapper stockItemMapper;

  public StockController(StockItemService stockItemService, StockItemMapper stockItemMapper) {
    this.stockItemService = stockItemService;
    this.stockItemMapper = stockItemMapper;
  }

  @PostMapping
  public ResponseEntity<ApiResponse<StockItemResponse>> create(
      @Valid @RequestBody CreateStockItemRequest request) {
    boolean stockItemExists = stockItemService.existsBySku(request.sku());
    if (stockItemExists) {
      throw new DuplicatedResourceException("sku", "exists on database");
    }

    CreateStockItemCommand command = stockItemMapper.toCommand(request);
    StockItem created = stockItemService.create(command);
    StockItemResponse response = stockItemMapper.toResponse(created);

    return ResponseEntity.created(URI.create("/stock-items/" + response.id()))
        .body(ApiResponse.ok(response));
  }
}
