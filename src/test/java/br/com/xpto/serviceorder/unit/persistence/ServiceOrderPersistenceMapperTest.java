package br.com.xpto.serviceorder.unit.persistence;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.xpto.serviceorder.domain.ServiceOrder;
import br.com.xpto.serviceorder.domain.ServiceOrderStatus;
import br.com.xpto.serviceorder.persistence.ServiceOrderPersistenceMapper;
import java.time.LocalDateTime;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("ServiceOrderPersistenceMapper - Unit Tests")
class ServiceOrderPersistenceMapperTest {

  private final ServiceOrderPersistenceMapper mapper = new ServiceOrderPersistenceMapper();

  @Test
  @DisplayName("Should keep every field in the domain to entity round trip")
  void shouldRoundTrip() {
    // Given
    var order =
        new ServiceOrder(
            10L,
            1L,
            2L,
            ServiceOrderStatus.IN_DIAGNOSIS,
            "Brake noise",
            "Worn pads",
            LocalDateTime.of(2026, 12, 29, 10, 0));

    // When
    var result = mapper.toDomain(mapper.toEntity(order));

    // Then
    assertThat(result).usingRecursiveComparison().isEqualTo(order);
  }
}
