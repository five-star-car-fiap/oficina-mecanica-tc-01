package br.com.xpto.stock.integration;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.xpto.shared.presentation.ApiResponse;
import br.com.xpto.stock.domain.StockItemMeasureUnit;
import br.com.xpto.stock.domain.StockItemType;
import br.com.xpto.stock.presentation.CreateStockItemRequest;
import br.com.xpto.stock.presentation.StockItemResponse;
import java.math.BigDecimal;
import java.net.URI;
import java.time.LocalDateTime;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
public class StockControllerIT {
  @Autowired private TestRestTemplate restTemplate;

  @Test
  @DisplayName("Should create stock item -PART- and return 201 Created when request is valid")
  void shouldReturnStockItemPartCreated() {
    // Given
    final var uri = URI.create("/v1/stocks");
    final var sku = "MAHLE-LX1234-PART";
    final var name = "Bieleta da suspensão dianteira";
    final var itemType = StockItemType.PART.toString();
    final var measureUnit = StockItemMeasureUnit.UNIT.toString();
    final var totalBalance = new BigDecimal("14.000");
    final var reservedBalance = BigDecimal.ZERO;
    final var unitPrice = new BigDecimal("78.50");
    final var request =
        new CreateStockItemRequest(sku, name, itemType, measureUnit, totalBalance, unitPrice);
    // When
    final var response =
        restTemplate.exchange(
            uri,
            HttpMethod.POST,
            new HttpEntity<>(request),
            new ParameterizedTypeReference<ApiResponse<StockItemResponse>>() {});

    // Then
    ApiResponse<StockItemResponse> body = response.getBody();
    assertThat(response).isNotNull();
    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
    assertThat(body.data()).isNotNull();
    assertThat(body.data().id()).isNotNull();
    assertThat(body.data().sku()).isEqualTo(sku);
    assertThat(body.data().name()).isEqualTo(name);
    assertThat(body.data().stockItemType()).isEqualTo(itemType);
    assertThat(body.data().stockItemMeasureUnit()).isEqualTo(measureUnit);
    assertThat(body.data().totalBalance()).isEqualByComparingTo(totalBalance);
    assertThat(body.data().reservedBalance()).isEqualByComparingTo(reservedBalance);
    assertThat(body.data().unitPrice()).isEqualByComparingTo(unitPrice);
  }

  @Test
  @DisplayName("Should create stock item -SUPPLY- and return 201 Created when request is valid")
  void shouldReturnStockItemSupplyCreated() {
    // Given
    final var uri = URI.create("/v1/stocks");
    final var sku = "MOTUL-8100XCLEAN-SUPPLY";
    final var name = "Óleo sintético 5W-30 C3";
    final var itemType = StockItemType.SUPPLY.toString();
    final var measureUnit = StockItemMeasureUnit.L.toString();
    final var totalBalance = new BigDecimal("50.000");
    final var reservedBalance = BigDecimal.ZERO;
    final var unitPrice = new BigDecimal("64.90");
    final var request =
        new CreateStockItemRequest(sku, name, itemType, measureUnit, totalBalance, unitPrice);
    // When
    final var response =
        restTemplate.exchange(
            uri,
            HttpMethod.POST,
            new HttpEntity<>(request),
            new ParameterizedTypeReference<ApiResponse<StockItemResponse>>() {});

    // Then
    ApiResponse<StockItemResponse> body = response.getBody();
    assertThat(response).isNotNull();
    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
    assertThat(body.data()).isNotNull();
    assertThat(body.data().id()).isNotNull();
    assertThat(body.data().sku()).isEqualTo(sku);
    assertThat(body.data().name()).isEqualTo(name);
    assertThat(body.data().stockItemType()).isEqualTo(itemType);
    assertThat(body.data().stockItemMeasureUnit()).isEqualTo(measureUnit);
    assertThat(body.data().totalBalance()).isEqualByComparingTo(totalBalance);
    assertThat(body.data().reservedBalance()).isEqualByComparingTo(reservedBalance);
    assertThat(body.data().unitPrice()).isEqualByComparingTo(unitPrice);
  }

  @Test
  @DisplayName("Should return conflict when stock item SKU already exists")
  void shouldReturnConflictWhenSkuAlreadyExists() {
    // Given
    final var uri = URI.create("/v1/stocks");
    final var sku = "TECFIL-PSL55-PART";
    final var name = "Filtro de óleo do motor";
    final var itemType = StockItemType.PART.toString();
    final var measureUnit = StockItemMeasureUnit.UNIT.toString();
    final var totalBalance = new BigDecimal("30.000");
    final var unitPrice = new BigDecimal("48.90");
    final var request =
        new CreateStockItemRequest(sku, name, itemType, measureUnit, totalBalance, unitPrice);

    // When
    final var response =
        restTemplate.exchange(
            uri,
            HttpMethod.POST,
            new HttpEntity<>(request),
            new ParameterizedTypeReference<ApiResponse<Object>>() {});

    // Then
    assertThat(response).isNotNull();
    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
    assertThat(response.getBody()).isNotNull();
    assertThat(response.getBody().data()).isNull();

    final var body = response.getBody();
    final var expectedErrorMessage = "Resource already exists.";
    final var expectedField = "sku";
    final var expectedFieldMessage = "exists on database";
    final var beforeRequest = LocalDateTime.now().minusSeconds(1);

    assertThat(response).isNotNull();
    assertThat(body).isNotNull();
    assertThat(body.data()).isNull();
    assertThat(body.error()).isNotNull();
    assertThat(body.error().message()).isEqualTo(expectedErrorMessage);
    assertThat(body.error().timestamp()).isNotNull().isAfterOrEqualTo(beforeRequest);
    assertThat(body.error().fields())
        .hasSize(1)
        .first()
        .satisfies(fieldError -> {
          assertThat(fieldError.field()).isEqualTo(expectedField);
          assertThat(fieldError.message()).isEqualTo(expectedFieldMessage);
        });
  }
}
