package br.com.xpto.serviceorder.unit.presentation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;

import br.com.xpto.serviceorder.application.ServiceOrderService;
import br.com.xpto.serviceorder.domain.ServiceOrder;
import br.com.xpto.serviceorder.domain.ServiceOrderStatus;
import br.com.xpto.serviceorder.presentation.CreateServiceOrderRequest;
import br.com.xpto.serviceorder.presentation.ServiceOrderController;
import br.com.xpto.serviceorder.presentation.ServiceOrderMapper;
import java.net.URI;
import java.time.LocalDateTime;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

@ExtendWith(MockitoExtension.class)
@DisplayName("ServiceOrderController - Unit Tests")
class ServiceOrderControllerTest {

  @Mock private ServiceOrderService service;

  @Test
  @DisplayName("Should return 201, Location and the mapped order")
  void shouldCreate() {
    // Given
    var mapper = new ServiceOrderMapper();
    var request = new CreateServiceOrderRequest(1L, 2L, "Brake noise");
    var now = LocalDateTime.of(2026, 12, 29, 10, 0);
    var order =
        new ServiceOrder(
            10L, 1L, 2L, ServiceOrderStatus.AWAITING_VEHICLE_DROP_OFF, "Brake noise", null, now);
    given(service.create(mapper.toCommand(request))).willReturn(order);

    // When
    var result = new ServiceOrderController(service, mapper).create(request);

    // Then
    assertThat(result.getStatusCode()).isEqualTo(HttpStatus.CREATED);
    assertThat(result.getHeaders().getLocation()).isEqualTo(URI.create("/v1/service-orders/10"));
    assertThat(result.getBody()).isNotNull();
    assertThat(result.getBody().data()).isEqualTo(mapper.toResponse(order));
    assertThat(result.getBody().data().status()).isEqualTo("AWAITING_VEHICLE_DROP_OFF");
  }
}
