package br.com.xpto.servicecatalog.integration;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.xpto.servicecatalog.persistence.ServiceCatalogItemJpaRepository;
import br.com.xpto.shared.presentation.ApiResponse;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.math.BigDecimal;
import java.net.URI;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
public class ServiceControllerIT {
  private static final URI SERVICES_URI = URI.create("/v1/services");

  @Autowired private TestRestTemplate restTemplate;
  @Autowired private ObjectMapper objectMapper;
  @Autowired private ServiceCatalogItemJpaRepository repository;

  @ParameterizedTest(name = "{0} with unitPrice {1}")
  @CsvSource({"Troca de oleo, 125.50", "Inspecao visual, 0.00", "Retifica, 9999999999.99"})
  @DisplayName("Should persist a service and return its data and Location")
  void shouldCreateService(String name, BigDecimal unitPrice) throws JsonProcessingException {
    final var response = createService(new CreateServiceRequest(name, unitPrice));

    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
    assertThat(response.getBody()).isNotNull();
    final var body =
        objectMapper.readValue(
            response.getBody(), new TypeReference<ApiResponse<ServiceResponse>>() {});
    assertThat(body.error()).isNull();
    final var service = body.data();
    assertThat(service).isNotNull();
    assertThat(service.id()).isNotNull();
    assertThat(service.name()).isEqualTo(name);
    assertThat(service.unitPrice()).isEqualByComparingTo(unitPrice);
    assertThat(response.getHeaders().getLocation())
        .isEqualTo(URI.create("/v1/services/%d".formatted(service.id())));

    assertThat(repository.findById(service.id())).hasValueSatisfying(saved -> {
      assertThat(saved.getName()).isEqualTo(name);
      assertThat(saved.getUnitPrice()).isEqualByComparingTo(unitPrice);
      assertThat(saved.getCreatedAt()).isNotNull();
      assertThat(saved.getUpdatedAt()).isNull();
    });
  }

  @Test
  @DisplayName("Should document the service creation responses and Location header")
  void shouldDocumentServiceCreation() {
    final var response = restTemplate.getForEntity("/v3/api-docs", JsonNode.class);

    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
    assertThat(response.getBody()).isNotNull();
    final var operation = response.getBody().at("/paths/~1v1~1services/post");
    assertThat(operation.at("/requestBody/content/application~1json").isObject()).isTrue();
    assertThat(operation.at("/responses/201/headers/Location").isObject()).isTrue();
    assertThat(operation.at("/responses/201/content").isObject()).isTrue();
    assertThat(operation.at("/responses/400/content/application~1json").isObject()).isTrue();
  }

  @ParameterizedTest(name = "{0}")
  @MethodSource("invalidRequests")
  @DisplayName("Should return 400 and identify the invalid field")
  void shouldRejectInvalidService(String scenario, CreateServiceRequest request, String field)
      throws JsonProcessingException {
    final var response = createService(request);

    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    assertThat(response.getBody()).isNotNull();
    final var body =
        objectMapper.readValue(response.getBody(), new TypeReference<ApiResponse<Void>>() {});
    assertThat(body.data()).isNull();
    assertThat(body.error()).isNotNull();
    assertThat(body.error().fields()).extracting(ApiResponse.FieldError::field).containsOnly(field);
  }

  private static Stream<Arguments> invalidRequests() {
    final var name = "Alinhamento";
    final var price = new BigDecimal("125.50");
    return Stream.of(
        Arguments.of("null name", new CreateServiceRequest(null, price), "name"),
        Arguments.of("empty name", new CreateServiceRequest("", price), "name"),
        Arguments.of("blank name", new CreateServiceRequest("   ", price), "name"),
        Arguments.of("Unicode blank name", new CreateServiceRequest("\u2003", price), "name"),
        Arguments.of(
            "name with 256 characters", new CreateServiceRequest("a".repeat(256), price), "name"),
        Arguments.of("null price", new CreateServiceRequest(name, null), "unitPrice"),
        Arguments.of(
            "negative price", new CreateServiceRequest(name, new BigDecimal("-0.01")), "unitPrice"),
        Arguments.of(
            "price with 11 integer digits",
            new CreateServiceRequest(name, new BigDecimal("10000000000.00")),
            "unitPrice"),
        Arguments.of(
            "price with 3 fractional digits",
            new CreateServiceRequest(name, new BigDecimal("125.501")),
            "unitPrice"));
  }

  private ResponseEntity<String> createService(CreateServiceRequest request) {
    return restTemplate.postForEntity(SERVICES_URI, request, String.class);
  }

  private record CreateServiceRequest(String name, BigDecimal unitPrice) {}

  private record ServiceResponse(Long id, String name, BigDecimal unitPrice) {}
}
