package br.com.xpto.servicecatalog.presentation;

import br.com.xpto.servicecatalog.application.CreateServiceCommand;
import br.com.xpto.servicecatalog.application.ServiceCatalogService;
import br.com.xpto.servicecatalog.domain.ServiceCatalogItem;
import br.com.xpto.shared.presentation.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.headers.Header;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import jakarta.validation.Valid;
import java.net.URI;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/v1/services")
public class ServiceCatalogController {

  private final ServiceCatalogService service;
  private final ServiceCatalogMapper mapper;

  public ServiceCatalogController(ServiceCatalogService service, ServiceCatalogMapper mapper) {
    this.service = service;
    this.mapper = mapper;
  }

  @Operation(summary = "Create a service in the catalog")
  @ApiResponses({
    @io.swagger.v3.oas.annotations.responses.ApiResponse(
        responseCode = "201",
        description = "Service created",
        useReturnTypeSchema = true,
        headers =
            @Header(
                name = HttpHeaders.LOCATION,
                description = "Path of the created service",
                required = true,
                schema = @Schema(type = "string", example = "/v1/services/1"))),
    @io.swagger.v3.oas.annotations.responses.ApiResponse(
        responseCode = "400",
        description = "Invalid request payload",
        content =
            @Content(mediaType = "application/json", schema = @Schema(implementation = ApiResponse.class)))
  })
  @PostMapping
  public ResponseEntity<ApiResponse<ServiceResponse>> create(
      @Valid @RequestBody CreateServiceRequest request) {
    CreateServiceCommand command = mapper.toCommand(request);
    ServiceCatalogItem created = service.create(command);
    ServiceResponse response = mapper.toResponse(created);

    return ResponseEntity.created(URI.create("/v1/services/%d".formatted(response.id())))
        .body(ApiResponse.ok(response));
  }
}
