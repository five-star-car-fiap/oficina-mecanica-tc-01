package br.com.xpto.serviceorder.unit.presentation;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.xpto.serviceorder.application.CreateServiceOrderCommand;
import br.com.xpto.serviceorder.domain.ServiceOrder;
import br.com.xpto.serviceorder.domain.ServiceOrderStatus;
import br.com.xpto.serviceorder.presentation.CreateServiceOrderRequest;
import br.com.xpto.serviceorder.presentation.ServiceOrderMapper;
import br.com.xpto.serviceorder.presentation.ServiceOrderResponse;
import java.time.LocalDateTime;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("ServiceOrderMapper - Unit Tests")
class ServiceOrderMapperTest {

  private final ServiceOrderMapper mapper = new ServiceOrderMapper();

  @Test
  @DisplayName("Should map the request to a command")
  void shouldMapRequestToCommand() {
    // Given
    var request = new CreateServiceOrderRequest(1L, 2L, "Brake noise");

    // When
    var command = mapper.toCommand(request);

    // Then
    assertThat(command).isEqualTo(new CreateServiceOrderCommand(1L, 2L, "Brake noise"));
  }

  @Test
  @DisplayName("Should map the domain order to a response")
  void shouldMapOrderToResponse() {
    // Given
    var now = LocalDateTime.of(2026, 12, 29, 10, 0);
    var order =
        new ServiceOrder(
            10L, 1L, 2L, ServiceOrderStatus.AWAITING_VEHICLE_DROP_OFF, "Brake noise", null, now);

    // When
    var response = mapper.toResponse(order);

    // Then
    assertThat(response)
        .isEqualTo(
            new ServiceOrderResponse(
                10L, 1L, 2L, "AWAITING_VEHICLE_DROP_OFF", "Brake noise", now));
  }
}
