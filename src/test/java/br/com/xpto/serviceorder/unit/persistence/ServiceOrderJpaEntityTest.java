package br.com.xpto.serviceorder.unit.persistence;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import br.com.xpto.serviceorder.domain.ServiceOrderStatus;
import br.com.xpto.serviceorder.persistence.ServiceOrderJpaEntity;
import java.time.LocalDateTime;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

@DisplayName("ServiceOrderJpaEntity - Unit Tests")
class ServiceOrderJpaEntityTest {

  private static final LocalDateTime NOW = LocalDateTime.of(2026, 12, 29, 10, 0);

  private ServiceOrderJpaEntity.Builder validBuilder() {
    return ServiceOrderJpaEntity.builder()
        .id(10L)
        .customerId(1L)
        .vehicleId(2L)
        .status(ServiceOrderStatus.IN_DIAGNOSIS)
        .reportedProblem("Brake noise")
        .diagnosis("Worn pads")
        .createdAt(NOW);
  }

  @Test
  @DisplayName("Should build an entity with every field")
  void shouldBuildEntity() {
    // Given
    var builder = validBuilder();

    // When
    var entity = builder.build();

    // Then
    assertThat(entity.getId()).isEqualTo(10L);
    assertThat(entity.getCustomerId()).isEqualTo(1L);
    assertThat(entity.getVehicleId()).isEqualTo(2L);
    assertThat(entity.getStatus()).isEqualTo(ServiceOrderStatus.IN_DIAGNOSIS);
    assertThat(entity.getReportedProblem()).isEqualTo("Brake noise");
    assertThat(entity.getDiagnosis()).isEqualTo("Worn pads");
    assertThat(entity.getCreatedAt()).isEqualTo(NOW);
  }

  @Test
  @DisplayName("Should reject missing required values")
  void shouldRejectNulls() {
    // When / Then
    assertThatThrownBy(() -> validBuilder().customerId(null).build())
        .hasMessage("customerId must not be null");
    assertThatThrownBy(() -> validBuilder().vehicleId(null).build())
        .hasMessage("vehicleId must not be null");
    assertThatThrownBy(() -> validBuilder().status(null).build())
        .hasMessage("status must not be null");
    assertThatThrownBy(() -> validBuilder().createdAt(null).build())
        .hasMessage("createdAt must not be null");
  }

  @ParameterizedTest
  @NullAndEmptySource
  @ValueSource(strings = "   ")
  @DisplayName("Should reject a blank reported problem")
  void shouldRejectBlankProblem(String problem) {
    // When / Then
    assertThatThrownBy(() -> validBuilder().reportedProblem(problem).build())
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessage("reportedProblem must not be blank");
  }
}
