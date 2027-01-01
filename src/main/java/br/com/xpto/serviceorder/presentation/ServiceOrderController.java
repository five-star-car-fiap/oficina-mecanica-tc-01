package br.com.xpto.serviceorder.presentation;

import br.com.xpto.serviceorder.application.ServiceOrderService;
import br.com.xpto.serviceorder.domain.ServiceOrder;
import br.com.xpto.shared.presentation.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import java.net.URI;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/v1/service-orders")
public class ServiceOrderController {

  private final ServiceOrderService serviceOrderService;
  private final ServiceOrderMapper serviceOrderMapper;

  public ServiceOrderController(
      ServiceOrderService serviceOrderService, ServiceOrderMapper serviceOrderMapper) {
    this.serviceOrderService = serviceOrderService;
    this.serviceOrderMapper = serviceOrderMapper;
  }

  @Operation(
      summary = "Open service order",
      description = "Opens a service order awaiting the vehicle drop-off")
  @ApiResponses({
    @io.swagger.v3.oas.annotations.responses.ApiResponse(
        responseCode = "201",
        description = "Service order opened"),
    @io.swagger.v3.oas.annotations.responses.ApiResponse(
        responseCode = "400",
        description = "Invalid request payload",
        content = @Content(schema = @Schema(implementation = ApiResponse.class))),
    @io.swagger.v3.oas.annotations.responses.ApiResponse(
        responseCode = "422",
        description = "Customer or vehicle does not exist",
        content = @Content(schema = @Schema(implementation = ApiResponse.class)))
  })
  @PostMapping
  public ResponseEntity<ApiResponse<ServiceOrderResponse>> create(
      @Valid @RequestBody CreateServiceOrderRequest request) {
    ServiceOrder created = serviceOrderService.create(serviceOrderMapper.toCommand(request));
    ServiceOrderResponse response = serviceOrderMapper.toResponse(created);

    return ResponseEntity.created(URI.create("/v1/service-orders/%d".formatted(response.id())))
        .body(ApiResponse.ok(response));
  }
}
