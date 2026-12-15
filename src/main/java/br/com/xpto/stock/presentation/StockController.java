package br.com.xpto.stock.presentation;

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
  public ResponseEntity<StockItemResponse> create(
      @Valid @RequestBody CreateStockItemRequest request) {
    CreateStockItemCommand command = stockItemMapper.toCommand(request);
    StockItem created = stockItemService.create(command);
    StockItemResponse response = stockItemMapper.toResponse(created);

    return ResponseEntity.created(URI.create("/stock-items/" + response.id())).body(response);
  }
}
