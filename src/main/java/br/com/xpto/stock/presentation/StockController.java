package br.com.xpto.stock.presentation;

import br.com.xpto.shared.exception.DuplicatedResourceException;
import br.com.xpto.shared.presentation.ApiResponse;
import br.com.xpto.stock.application.CreateStockItemCommand;
import br.com.xpto.stock.application.StockItemService;
import br.com.xpto.stock.application.UpdateStockItemCommand;
import br.com.xpto.stock.domain.StockItem;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.net.URI;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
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

  @Operation(
      summary = "List stock items or find one by SKU",
      description =
          "Omit sku to list stock items in ascending ID order. Pages beyond the last are empty. "
              + "Supply sku to look up one stock item; page and size apply only to the list.")
  @ApiResponses({
    @io.swagger.v3.oas.annotations.responses.ApiResponse(
        responseCode = "200",
        description = "Stock item page or the stock item matching sku",
        useReturnTypeSchema = true),
    @io.swagger.v3.oas.annotations.responses.ApiResponse(
        responseCode = "400",
        description = "Invalid pagination parameters",
        content = @Content(schema = @Schema(implementation = ApiResponse.class)))
  })
  @GetMapping(params = "!sku")
  public ResponseEntity<ApiResponse<StockPageResponse>> listStockItems(
      @Parameter(description = "Zero-based page number")
          @RequestParam(name = "page", defaultValue = "0")
          @Min(0)
          int page,
      @Parameter(description = "Number of items per page")
          @RequestParam(name = "size", defaultValue = "20")
          @Min(1)
          @Max(100)
          int size) {
    var items = stockItemService.listStockItems(page, size);
    return ResponseEntity.ok(ApiResponse.ok(stockItemMapper.toPageResponse(items)));
  }

  @Operation(
      summary = "Find stock item by ID",
      description = "Returns the stock item for the given ID")
  @ApiResponses({
    @io.swagger.v3.oas.annotations.responses.ApiResponse(
        responseCode = "200",
        description = "Stock item found"),
    @io.swagger.v3.oas.annotations.responses.ApiResponse(
        responseCode = "400",
        description = "Invalid stock item ID",
        content = @Content(schema = @Schema(implementation = ApiResponse.class))),
    @io.swagger.v3.oas.annotations.responses.ApiResponse(
        responseCode = "404",
        description = "Stock item not found",
        content = @Content(schema = @Schema(implementation = ApiResponse.class)))
  })
  @GetMapping("/{id}")
  public ResponseEntity<ApiResponse<StockItemResponse>> getStockItemById(
      @PathVariable("id") @Positive(message = "Stock item ID must be positive.") Long id) {
    StockItem item = stockItemService.getStockItemById(id);
    StockItemResponse response = stockItemMapper.toResponse(item);

    return ResponseEntity.ok(ApiResponse.ok(response));
  }

  @Operation(
      summary = "Find stock item by SKU",
      description = "Returns the stock item for the given SKU")
  @ApiResponses({
    @io.swagger.v3.oas.annotations.responses.ApiResponse(
        responseCode = "200",
        description = "Stock item found"),
    @io.swagger.v3.oas.annotations.responses.ApiResponse(
        responseCode = "400",
        description = "Invalid SKU",
        content = @Content(schema = @Schema(implementation = ApiResponse.class))),
    @io.swagger.v3.oas.annotations.responses.ApiResponse(
        responseCode = "404",
        description = "Stock item not found",
        content = @Content(schema = @Schema(implementation = ApiResponse.class)))
  })
  @GetMapping(params = "sku")
  public ResponseEntity<ApiResponse<StockItemResponse>> getStockItemBySku(
      @Parameter(description = "Stock item SKU. Omit it to list stock items.")
          @RequestParam("sku")
          @NotBlank(message = "SKU is required")
          @Size(min = 5, max = 40, message = "SKU must be between 5 and 40 characters")
          @Pattern(
              regexp = "^[A-Z0-9]+(?:-[A-Z0-9]+)*-(?:PART|SUPPLY)$",
              message = "SKU must follow the MANUFACTURER-CODE-(PART|SUPPLY) pattern")
          String sku) {
    StockItem item = stockItemService.getStockItemBySku(sku);
    StockItemResponse response = stockItemMapper.toResponse(item);

    return ResponseEntity.ok(ApiResponse.ok(response));
  }

  @Operation(
      summary = "Update stock item",
      description = "Updates the name and unit price of a PART or SUPPLY item.")
  @ApiResponses({
    @io.swagger.v3.oas.annotations.responses.ApiResponse(
        responseCode = "200",
        description = "Stock item updated",
        useReturnTypeSchema = true),
    @io.swagger.v3.oas.annotations.responses.ApiResponse(
        responseCode = "400",
        description = "Invalid stock item ID or request payload",
        content = @Content(schema = @Schema(implementation = ApiResponse.class))),
    @io.swagger.v3.oas.annotations.responses.ApiResponse(
        responseCode = "404",
        description = "Stock item not found",
        content = @Content(schema = @Schema(implementation = ApiResponse.class)))
  })
  @PutMapping("/{id}")
  public ResponseEntity<ApiResponse<StockItemResponse>> update(
      @PathVariable("id") @Positive(message = "Stock item ID must be positive.") Long id,
      @Valid @RequestBody UpdateStockItemRequest request) {
    UpdateStockItemCommand command = stockItemMapper.toCommand(id, request);
    StockItem updated = stockItemService.update(command);
    return ResponseEntity.ok(ApiResponse.ok(stockItemMapper.toResponse(updated)));
  }

  @Operation(
      summary = "Create stock item",
      description = "Creates a new PART or SUPPLY item if SKU does not exist")
  @ApiResponses({
    @io.swagger.v3.oas.annotations.responses.ApiResponse(
        responseCode = "201",
        description = "Stock item created"),
    @io.swagger.v3.oas.annotations.responses.ApiResponse(
        responseCode = "400",
        description = "Invalid request payload",
        content = @Content(schema = @Schema(implementation = ApiResponse.class))),
    @io.swagger.v3.oas.annotations.responses.ApiResponse(
        responseCode = "409",
        description = "SKU already exists",
        content = @Content(schema = @Schema(implementation = ApiResponse.class)))
  })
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

    return ResponseEntity.created(URI.create("/v1/stocks/%d".formatted(response.id())))
        .body(ApiResponse.ok(response));
  }
}
