package br.com.xpto.serviceorder.integration;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.xpto.serviceorder.persistence.ServiceOrderJpaRepository;
import br.com.xpto.vehicle.persistence.VehicleJpaEntity;
import br.com.xpto.vehicle.persistence.VehicleJpaRepository;
import com.fasterxml.jackson.databind.JsonNode;
import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
class ServiceOrderControllerIT {

  private static final String URI = "/v1/service-orders";
  private static final long CUSTOMER_ID = 1L;

  @Autowired private TestRestTemplate restTemplate;
  @Autowired private ServiceOrderJpaRepository repository;
  @Autowired private VehicleJpaRepository vehicleRepository;

  private Long vehicleId;

  @BeforeEach
  void createVehicle() {
    vehicleId =
        vehicleRepository
            .save(new VehicleJpaEntity(null, "SOR1D23", "Ford KA", "White", 2020, null, null))
            .getId();
  }

  /** Orders go first: the foreign key would block other tests from deleting vehicles. */
  @AfterEach
  void cleanUp() {
    repository.deleteAll();
    vehicleRepository.deleteById(vehicleId);
  }

  private Map<String, Object> body(Object customerId, Object vehicle, Object problem) {
    Map<String, Object> body = new HashMap<>();
    body.put("customerId", customerId);
    body.put("vehicleId", vehicle);
    body.put("reportedProblem", problem);
    return body;
  }

  @Test
  @DisplayName("Should return 201 and persist the order")
  void shouldCreate() {
    // Given
    var request = body(CUSTOMER_ID, vehicleId, "Brake noise");

    // When
    var response = restTemplate.postForEntity(URI, request, JsonNode.class);

    // Then
    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
    var data = response.getBody().get("data");
    assertThat(data.get("status").asText()).isEqualTo("AWAITING_VEHICLE_DROP_OFF");
    assertThat(data.get("customerId").asLong()).isEqualTo(CUSTOMER_ID);
    assertThat(response.getHeaders().getLocation())
        .hasToString(URI + "/" + data.get("id").asLong());
    assertThat(repository.findById(data.get("id").asLong()))
        .get()
        .satisfies(
            order -> {
              assertThat(order.getVehicleId()).isEqualTo(vehicleId);
              assertThat(order.getReportedProblem()).isEqualTo("Brake noise");
              assertThat(order.getCreatedAt()).isNotNull();
            });
  }

  @Test
  @DisplayName("Should allow several orders for the same vehicle")
  void shouldAllowSeveralOrdersForTheSameVehicle() {
    // Given
    var request = body(CUSTOMER_ID, vehicleId, "Brake noise");
    restTemplate.postForEntity(URI, request, JsonNode.class);

    // When
    var second = restTemplate.postForEntity(URI, request, JsonNode.class);

    // Then
    assertThat(second.getStatusCode()).isEqualTo(HttpStatus.CREATED);
    assertThat(repository.count()).isEqualTo(2);
  }

  @ParameterizedTest
  @CsvSource(
      value = {
        "null, 1, Noise, customerId",
        "0, 1, Noise, customerId",
        "1, null, Noise, vehicleId",
        "1, -1, Noise, vehicleId",
        "1, 1, null, reportedProblem",
        "1, 1, '   ', reportedProblem"
      },
      nullValues = "null")
  @DisplayName("Should return 400 for an invalid request")
  void shouldReturnBadRequest(Long customerId, Long vehicle, String problem, String field) {
    // Given
    var request = body(customerId, vehicle, problem);

    // When
    var response = restTemplate.postForEntity(URI, request, JsonNode.class);

    // Then
    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    assertThat(response.getBody().at("/error/fields/0/field").asText()).isEqualTo(field);
    assertThat(repository.count()).isZero();
  }

  @Test
  @DisplayName("Should accept a reported problem with exactly 1000 characters")
  void shouldAcceptProblemAtTheLimit() {
    // Given
    var request = body(CUSTOMER_ID, vehicleId, "a".repeat(1000));

    // When
    var response = restTemplate.postForEntity(URI, request, JsonNode.class);

    // Then
    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
    assertThat(repository.count()).isEqualTo(1);
  }

  @Test
  @DisplayName("Should return 400 for a reported problem above 1000 characters")
  void shouldRejectTooLongProblem() {
    // Given
    var request = body(CUSTOMER_ID, vehicleId, "a".repeat(1001));

    // When
    var response = restTemplate.postForEntity(URI, request, JsonNode.class);

    // Then
    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    assertThat(response.getBody().at("/error/fields/0/field").asText())
        .isEqualTo("reportedProblem");
    assertThat(repository.count()).isZero();
  }

  @Test
  @DisplayName("Should return 422 for an unknown customer")
  void shouldRejectUnknownCustomer() {
    // Given
    var request = body(999L, vehicleId, "Noise");

    // When
    var response = restTemplate.postForEntity(URI, request, JsonNode.class);

    // Then
    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.UNPROCESSABLE_ENTITY);
    assertThat(response.getBody().at("/error/fields/0/field").asText()).isEqualTo("customerId");
    assertThat(response.getBody().at("/error/fields/0/message").asText())
        .isEqualTo("Customer with ID 999 was not found.");
    assertThat(repository.count()).isZero();
  }

  @Test
  @DisplayName("Should return 422 for an unknown vehicle")
  void shouldRejectUnknownVehicle() {
    // Given
    var request = body(CUSTOMER_ID, 999999L, "Noise");

    // When
    var response = restTemplate.postForEntity(URI, request, JsonNode.class);

    // Then
    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.UNPROCESSABLE_ENTITY);
    assertThat(response.getBody().at("/error/fields/0/field").asText()).isEqualTo("vehicleId");
    assertThat(response.getBody().at("/error/fields/0/message").asText())
        .isEqualTo("Vehicle with ID 999999 was not found.");
    assertThat(repository.count()).isZero();
  }
}
