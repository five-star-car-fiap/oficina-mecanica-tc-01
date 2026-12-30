package br.com.xpto.serviceorder.unit.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import br.com.xpto.serviceorder.domain.ServiceOrder;
import br.com.xpto.serviceorder.domain.ServiceOrderStatus;
import java.time.LocalDateTime;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

@DisplayName("ServiceOrder - Unit Tests")
class ServiceOrderTest {

  private static final LocalDateTime NOW = LocalDateTime.of(2026, 12, 29, 10, 0);

  @Test
  @DisplayName("Should open an order awaiting the vehicle drop-off")
  void shouldCreateNewOrder() {
    // Given
    var problem = "  Brake noise  ";

    // When
    var order = ServiceOrder.createNew(1L, 2L, problem, NOW);

    // Then
    assertThat(order.id()).isNull();
    assertThat(order.customerId()).isEqualTo(1L);
    assertThat(order.vehicleId()).isEqualTo(2L);
    assertThat(order.status()).isEqualTo(ServiceOrderStatus.AWAITING_VEHICLE_DROP_OFF);
    assertThat(order.reportedProblem()).isEqualTo("Brake noise");
    assertThat(order.diagnosis()).isNull();
    assertThat(order.createdAt()).isEqualTo(NOW);
  }

  @ParameterizedTest
  @NullAndEmptySource
  @ValueSource(strings = "   ")
  @DisplayName("Should reject a blank reported problem")
  void shouldRejectBlankProblem(String problem) {
    // When / Then
    assertThatThrownBy(() -> ServiceOrder.createNew(1L, 2L, problem, NOW))
        .isInstanceOf(IllegalArgumentException.class);
  }

  @Test
  @DisplayName("Should accept a reported problem with exactly 1000 characters")
  void shouldAcceptProblemAtTheLimit() {
    // Given
    var problem = "a".repeat(1000);

    // When
    var order = ServiceOrder.createNew(1L, 2L, problem, NOW);

    // Then
    assertThat(order.reportedProblem()).isEqualTo(problem);
  }

  @Test
  @DisplayName("Should reject a reported problem above 1000 characters")
  void shouldRejectTooLongProblem() {
    // Given
    var problem = "a".repeat(1001);

    // When / Then
    assertThatThrownBy(() -> ServiceOrder.createNew(1L, 2L, problem, NOW))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessage("reportedProblem must have at most 1000 characters");
  }

  @ParameterizedTest
  @ValueSource(longs = {0, -1})
  @DisplayName("Should reject non positive IDs")
  void shouldRejectNonPositiveIds(long id) {
    // When / Then
    assertThatThrownBy(() -> ServiceOrder.createNew(id, 2L, "Noise", NOW))
        .hasMessage("customerId must be greater than zero");
    assertThatThrownBy(() -> ServiceOrder.createNew(1L, id, "Noise", NOW))
        .hasMessage("vehicleId must be greater than zero");
  }

  @Test
  @DisplayName("Should reject missing required values")
  void shouldRejectNulls() {
    // When / Then
    assertThatThrownBy(() -> ServiceOrder.createNew(null, 2L, "Noise", NOW))
        .hasMessage("customerId is required");
    assertThatThrownBy(() -> ServiceOrder.createNew(1L, null, "Noise", NOW))
        .hasMessage("vehicleId is required");
    assertThatThrownBy(() -> ServiceOrder.createNew(1L, 2L, "Noise", null))
        .hasMessage("createdAt is required");
    assertThatThrownBy(() -> new ServiceOrder.Builder().customerId(1L).vehicleId(2L).build())
        .hasMessage("status is required");
  }
}
