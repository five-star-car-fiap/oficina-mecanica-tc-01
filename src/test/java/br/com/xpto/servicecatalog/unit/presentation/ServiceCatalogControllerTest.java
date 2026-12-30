package br.com.xpto.servicecatalog.unit.presentation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;

import br.com.xpto.servicecatalog.application.CreateServiceCommand;
import br.com.xpto.servicecatalog.application.ServiceCatalogService;
import br.com.xpto.servicecatalog.domain.ServiceCatalogItem;
import br.com.xpto.servicecatalog.presentation.CreateServiceRequest;
import br.com.xpto.servicecatalog.presentation.ServiceCatalogController;
import br.com.xpto.servicecatalog.presentation.ServiceCatalogMapper;
import java.math.BigDecimal;
import java.net.URI;
import java.time.LocalDateTime;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

@ExtendWith(MockitoExtension.class)
@DisplayName("Service catalog controller")
class ServiceCatalogControllerTest {

  @Mock private ServiceCatalogService service;

  @Test
  @DisplayName("Should use the saved ID and return the mapped service")
  void shouldReturnCreatedService() {
    // Given
    var controller = new ServiceCatalogController(service, new ServiceCatalogMapper());
    var price = new BigDecimal("125.50");
    var request = new CreateServiceRequest("Alignment", price);
    var saved = new ServiceCatalogItem(7L, "Alignment", price, LocalDateTime.now(), null);
    given(service.create(new CreateServiceCommand(request.name(), request.unitPrice())))
        .willReturn(saved);

    // When
    var response = controller.create(request);

    // Then
    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
    assertThat(response.getHeaders().getLocation()).isEqualTo(URI.create("/v1/services/7"));
    assertThat(response.getBody()).isNotNull();
    assertThat(response.getBody().error()).isNull();
    assertThat(response.getBody().data()).satisfies(data -> {
      assertThat(data.id()).isEqualTo(saved.id());
      assertThat(data.name()).isEqualTo(saved.name());
      assertThat(data.unitPrice()).isEqualByComparingTo(saved.unitPrice());
    });
  }
}
