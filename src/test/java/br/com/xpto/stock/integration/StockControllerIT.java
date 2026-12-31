package br.com.xpto.stock.integration;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.xpto.shared.presentation.ApiResponse;
import br.com.xpto.stock.domain.StockItemMeasureUnit;
import br.com.xpto.stock.domain.StockItemType;
import br.com.xpto.stock.persistence.StockItemJpaEntity;
import br.com.xpto.stock.persistence.StockItemJpaRepository;
import br.com.xpto.stock.presentation.CreateStockItemRequest;
import br.com.xpto.stock.presentation.StockItemResponse;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.math.BigDecimal;
import java.net.URI;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
public class StockControllerIT {
  private static final long SEEDED_STOCK_ID = 1L;
  private static final String SEEDED_STOCK_SKU = "TECFIL-PSL55-PART";

  @Autowired private TestRestTemplate restTemplate;
  @Autowired private ObjectMapper objectMapper;
  @Autowired private StockItemJpaRepository stockItemRepository;

  @Test
  @DisplayName("Should create a stock item -PART- and allow lookup at its Location")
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

    final var location = response.getHeaders().getLocation();
    assertThat(location).isEqualTo(URI.create("/v1/stocks/%d".formatted(body.data().id())));

    final var lookup =
        restTemplate.exchange(
            location.toString(),
            HttpMethod.GET,
            HttpEntity.EMPTY,
            new ParameterizedTypeReference<ApiResponse<StockItemResponse>>() {});

    assertThat(lookup.getStatusCode()).isEqualTo(HttpStatus.OK);
    assertThat(lookup.getBody()).isNotNull();
    final var found = lookup.getBody().data();
    assertThat(found).isNotNull();
    assertThat(found.id()).isEqualTo(body.data().id());
    assertThat(found.sku()).isEqualTo(sku);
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
    final var beforeRequest = LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS);
    final var response =
        restTemplate.exchange(
            uri,
            HttpMethod.POST,
            new HttpEntity<>(request),
            new ParameterizedTypeReference<ApiResponse<Object>>() {});
    final var afterRequest = LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS);

    // Then
    assertThat(response).isNotNull();
    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
    assertThat(response.getBody()).isNotNull();
    assertThat(response.getBody().data()).isNull();

    final var body = response.getBody();
    final var expectedErrorMessage = "Resource already exists.";
    final var expectedField = "sku";
    final var expectedFieldMessage = "exists on database";

    assertThat(response).isNotNull();
    assertThat(body).isNotNull();
    assertThat(body.data()).isNull();
    assertThat(body.error()).isNotNull();
    assertThat(body.error().message()).isEqualTo(expectedErrorMessage);
    assertThat(body.error().timestamp()).isNotNull().isBetween(beforeRequest, afterRequest);
    assertThat(body.error().fields())
        .hasSize(1)
        .first()
        .satisfies(fieldError -> {
          assertThat(fieldError.field()).isEqualTo(expectedField);
          assertThat(fieldError.message()).isEqualTo(expectedFieldMessage);
        });
  }

  @Test
  @DisplayName("Should return 200 and the stock item for an existing ID")
  void shouldReturnStockItemById() throws JsonProcessingException {
    final var response =
        restTemplate.getForEntity("/v1/stocks/{id}", String.class, SEEDED_STOCK_ID);

    assertSeededStockItem(response);
  }

  @Test
  @DisplayName("Should return 200 and the stock item for an existing SKU")
  void shouldReturnStockItemBySku() throws JsonProcessingException {
    final var response =
        restTemplate.getForEntity("/v1/stocks?sku={sku}", String.class, SEEDED_STOCK_SKU);

    assertSeededStockItem(response);
  }

  @Test
  @DisplayName("Should return 404 for an unknown stock item ID")
  void shouldReturnNotFoundForUnknownId() {
    final var response =
        restTemplate.getForEntity("/v1/stocks/{id}", JsonNode.class, Long.MAX_VALUE);

    assertStockItemNotFound(response);
  }

  @Test
  @DisplayName("Should return 404 for an unknown stock item SKU")
  void shouldReturnNotFoundForUnknownSku() {
    final var response =
        restTemplate.getForEntity("/v1/stocks?sku={sku}", JsonNode.class, "UNKNOWN-999999-PART");

    assertStockItemNotFound(response);
  }

  @ParameterizedTest
  @ValueSource(longs = {0L, -1L})
  @DisplayName("Should return 400 for a non-positive stock item ID")
  void shouldReturnBadRequestForNonPositiveId(long id) {
    final var response = restTemplate.getForEntity("/v1/stocks/{id}", Void.class, id);

    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
  }

  @ParameterizedTest
  @ValueSource(
      strings = {
        "",
        " ",
        "TECFIL-PSL55-PAR",
        "tecfil-psl55-part",
        "TECFIL_PSL55_PART",
        "ABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789-PART"
      })
  @DisplayName("Should return 400 for an invalid stock item SKU")
  void shouldReturnBadRequestForInvalidSku(String sku) {
    final var response = restTemplate.getForEntity("/v1/stocks?sku={sku}", Void.class, sku);

    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
  }

  @Test
  @DisplayName("Should return the first 20 stock items by default in ascending ID order")
  void shouldReturnDefaultStockPage() throws JsonProcessingException {
    final var totalElements = stockItemRepository.count();

    final var page = getStockPage("/v1/stocks");

    assertThat(page.page()).isEqualTo(0);
    assertThat(page.size()).isEqualTo(20);
    assertThat(page.totalElements()).isEqualTo(totalElements);
    assertThat(page.totalPages()).isEqualTo(Math.toIntExact(Math.ceilDiv(totalElements, 20)));
    assertThat(page.content()).hasSize(20);
    assertThat(page.content())
        .extracting(StockItemResponse::id)
        .startsWith(SEEDED_STOCK_ID)
        .doesNotHaveDuplicates()
        .isSorted();
    assertThat(page.content().getFirst().sku()).isEqualTo(SEEDED_STOCK_SKU);
  }

  @Test
  @DisplayName("Should return consecutive stock pages in ascending ID order without duplicates")
  void shouldReturnConsecutiveStockPages() throws JsonProcessingException {
    final var totalElements = stockItemRepository.count();
    final var totalPages = Math.toIntExact(Math.ceilDiv(totalElements, 2));

    final var firstPage = getStockPage("/v1/stocks?page=0&size=2");
    final var secondPage = getStockPage("/v1/stocks?page=1&size=2");

    assertThat(firstPage.page()).isEqualTo(0);
    assertThat(secondPage.page()).isEqualTo(1);
    assertThat(List.of(firstPage, secondPage)).allSatisfy(page -> {
      assertThat(page.size()).isEqualTo(2);
      assertThat(page.totalElements()).isEqualTo(totalElements);
      assertThat(page.totalPages()).isEqualTo(totalPages);
    });
    assertThat(firstPage.content()).extracting(StockItemResponse::id).containsExactly(1L, 2L);
    assertThat(secondPage.content()).extracting(StockItemResponse::id).containsExactly(3L, 4L);
  }

  @Test
  @DisplayName("Should return an empty list for the first page beyond the last stock page")
  void shouldReturnEmptyStockPageBeyondLastPage() throws JsonProcessingException {
    final var totalElements = stockItemRepository.count();
    final var totalPages = Math.toIntExact(Math.ceilDiv(totalElements, 20));

    final var page = getStockPage("/v1/stocks?page=%d&size=20".formatted(totalPages));

    assertThat(page.page()).isEqualTo(totalPages);
    assertThat(page.size()).isEqualTo(20);
    assertThat(page.totalElements()).isEqualTo(totalElements);
    assertThat(page.totalPages()).isEqualTo(totalPages);
    assertThat(page.content()).isEmpty();
  }

  @Test
  @DisplayName("Should accept the maximum stock page size of 100")
  void shouldAcceptMaximumStockPageSize() throws JsonProcessingException {
    final var totalElements = stockItemRepository.count();

    final var page = getStockPage("/v1/stocks?size=100");

    assertThat(page.page()).isEqualTo(0);
    assertThat(page.size()).isEqualTo(100);
    assertThat(page.totalElements()).isEqualTo(totalElements);
    assertThat(page.totalPages()).isEqualTo(Math.toIntExact(Math.ceilDiv(totalElements, 100)));
    assertThat(page.content()).hasSize((int) Math.min(totalElements, 100));
  }

  @ParameterizedTest
  @CsvSource({"page,-1", "size,0", "size,-1", "size,101", "page,abc", "size,abc"})
  @DisplayName("Should return 400 for invalid stock pagination parameters")
  void shouldReturnBadRequestForInvalidStockPagination(String field, String value)
      throws JsonProcessingException {
    final var response =
        restTemplate.getForEntity("/v1/stocks?%s={value}".formatted(field), String.class, value);

    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    assertThat(response.getBody()).isNotNull();
    final var body =
        objectMapper.readValue(response.getBody(), new TypeReference<ApiResponse<Void>>() {});
    assertThat(body.data()).isNull();
    assertThat(body.error()).isNotNull();
    assertThat(body.error().fields())
        .extracting(ApiResponse.FieldError::field)
        .containsExactly(field);
  }

  @ParameterizedTest
  @CsvSource({"PART, UNIT, 92.75", "SUPPLY, L, 92.75", "SUPPLY, L, 0.00"})
  @DisplayName("Should update stock item name and unit price and preserve the other item details")
  void shouldUpdateStockItem(
      StockItemType itemType, StockItemMeasureUnit measureUnit, BigDecimal unitPrice) {
    final var item = createStockItemForUpdate(itemType, measureUnit);
    final var request = new StockItemUpdate("Updated stock item", unitPrice);

    try {
      final var response =
          restTemplate.exchange(
              "/v1/stocks/{id}",
              HttpMethod.PUT,
              new HttpEntity<>(request),
              new ParameterizedTypeReference<ApiResponse<StockItemResponse>>() {},
              item.getId());

      assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
      assertThat(response.getBody()).isNotNull();
      assertThat(response.getBody().error()).isNull();

      final var lookup =
          restTemplate.exchange(
              "/v1/stocks/{id}",
              HttpMethod.GET,
              HttpEntity.EMPTY,
              new ParameterizedTypeReference<ApiResponse<StockItemResponse>>() {},
              item.getId());

      assertThat(lookup.getStatusCode()).isEqualTo(HttpStatus.OK);
      assertThat(lookup.getBody()).isNotNull();
      assertThat(lookup.getBody().error()).isNull();
      final var found = lookup.getBody().data();
      assertThat(found).isNotNull();
      assertThat(found.name()).isEqualTo(request.name());
      assertThat(found.unitPrice()).isEqualByComparingTo(request.unitPrice());
      assertThat(found.id()).isEqualTo(item.getId());
      assertThat(found.sku()).isEqualTo(item.getSku());
      assertThat(found.stockItemType()).isEqualTo(itemType.toString());
      assertThat(found.stockItemMeasureUnit()).isEqualTo(measureUnit.toString());
      assertThat(found.createdAt()).isEqualTo(item.getCreatedAt());
      assertThat(found.totalBalance()).isEqualByComparingTo("14.000");
      assertThat(found.reservedBalance()).isEqualByComparingTo("3.000");
      assertThat(found.availableBalance()).isEqualByComparingTo("11.000");
      final var persisted = stockItemRepository.findById(item.getId()).orElseThrow();
      assertThat(persisted.getUpdatedAt()).isAfter(item.getUpdatedAt());
      assertThat(found.updatedAt())
          .isEqualTo(persisted.getUpdatedAt().truncatedTo(ChronoUnit.SECONDS));
      assertThat(response.getBody().data())
          .usingRecursiveComparison()
          .withComparatorForType(BigDecimal::compareTo, BigDecimal.class)
          .isEqualTo(found);
    } finally {
      stockItemRepository.deleteById(item.getId());
    }
  }

  @Test
  @DisplayName("Should return 404 when updating an unknown stock item ID")
  void shouldReturnNotFoundWhenUpdatingUnknownId() {
    final var request = new StockItemUpdate("Updated stock item", new BigDecimal("92.75"));

    final var response = updateStockItem(Long.MAX_VALUE, request);

    assertStockItemNotFound(response);
  }

  @ParameterizedTest
  @ValueSource(longs = {0L, -1L})
  @DisplayName("Should return 400 when updating a non-positive stock item ID")
  void shouldReturnBadRequestWhenUpdatingNonPositiveId(long id) {
    final var request = new StockItemUpdate("Updated stock item", new BigDecimal("92.75"));

    final var response = updateStockItem(id, request);

    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
  }

  @ParameterizedTest
  @MethodSource("invalidStockItemUpdates")
  @DisplayName("Should return 400 when updating a stock item with an invalid name or unit price")
  void shouldReturnBadRequestForInvalidStockItemUpdate(
      String field, String name, BigDecimal unitPrice) throws JsonProcessingException {
    final var item = createStockItemForUpdate(StockItemType.PART, StockItemMeasureUnit.UNIT);
    final var request = new StockItemUpdate(name, unitPrice);

    try {
      final var response = updateStockItem(item.getId(), request);

      assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
      assertThat(response.getBody()).isNotNull();
      final var body =
          objectMapper.treeToValue(response.getBody(), new TypeReference<ApiResponse<Void>>() {});
      assertThat(body.data()).isNull();
      assertThat(body.error()).isNotNull();
      assertThat(body.error().fields())
          .extracting(ApiResponse.FieldError::field)
          .containsExactly(field);
    } finally {
      stockItemRepository.deleteById(item.getId());
    }
  }

  private static Stream<Arguments> invalidStockItemUpdates() {
    final var name = "Updated stock item";
    final var unitPrice = new BigDecimal("92.75");
    return Stream.of(
        Arguments.of("name", null, unitPrice),
        Arguments.of("name", "", unitPrice),
        Arguments.of("name", "A".repeat(256), unitPrice),
        Arguments.of("unitPrice", name, null),
        Arguments.of("unitPrice", name, new BigDecimal("-0.01")),
        Arguments.of("unitPrice", name, new BigDecimal("10000000000.00")),
        Arguments.of("unitPrice", name, new BigDecimal("1E+2147483647")),
        Arguments.of("unitPrice", name, new BigDecimal("0.001")));
  }

  private StockItemJpaEntity createStockItemForUpdate(
      StockItemType itemType, StockItemMeasureUnit measureUnit) {
    return stockItemRepository.save(
        StockItemJpaEntity.builder()
            .sku("TEST-UPDATE-" + itemType)
            .name("Original stock item")
            .stockItemType(itemType)
            .stockItemMeasureUnit(measureUnit)
            .totalBalance(new BigDecimal("14.000"))
            .reservedBalance(new BigDecimal("3.000"))
            .unitPrice(new BigDecimal("78.50"))
            .createdAt(LocalDateTime.of(2025, 1, 1, 12, 0))
            .build());
  }

  private ResponseEntity<JsonNode> updateStockItem(long id, StockItemUpdate request) {
    return restTemplate.exchange(
        "/v1/stocks/{id}", HttpMethod.PUT, new HttpEntity<>(request), JsonNode.class, id);
  }

  private record StockItemUpdate(String name, BigDecimal unitPrice) {}

  private StockPage getStockPage(String path) throws JsonProcessingException {
    final var response = restTemplate.getForEntity(path, String.class);

    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
    assertThat(response.getBody()).isNotNull();
    final var body =
        objectMapper.readValue(response.getBody(), new TypeReference<ApiResponse<StockPage>>() {});
    assertThat(body.error()).isNull();
    assertThat(body.data()).isNotNull();
    return body.data();
  }

  private record StockPage(
      List<StockItemResponse> content, Integer page, Integer size, Long totalElements,
      Integer totalPages) {}

  private void assertSeededStockItem(ResponseEntity<String> response) throws JsonProcessingException {
    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
    assertThat(response.getBody()).isNotNull();
    final var body =
        objectMapper.readValue(
            response.getBody(), new TypeReference<ApiResponse<StockItemResponse>>() {});
    assertThat(body.error()).isNull();
    final var item = body.data();
    assertThat(item).isNotNull();
    assertThat(item.id()).isEqualTo(SEEDED_STOCK_ID);
    assertThat(item.sku()).isEqualTo(SEEDED_STOCK_SKU);
    assertThat(item.name()).isEqualTo("Filtro de óleo do motor");
    assertThat(item.stockItemType()).isEqualTo(StockItemType.PART.toString());
    assertThat(item.stockItemMeasureUnit()).isEqualTo(StockItemMeasureUnit.UNIT.toString());
    assertThat(item.totalBalance()).isEqualByComparingTo("30.000");
    assertThat(item.reservedBalance()).isEqualByComparingTo("2.000");
    assertThat(item.availableBalance()).isEqualByComparingTo("28.000");
    assertThat(item.unitPrice()).isEqualByComparingTo("48.90");
    assertThat(item.createdAt()).isNotNull();
    assertThat(item.updatedAt()).isNull();
  }

  private void assertStockItemNotFound(ResponseEntity<JsonNode> response) {
    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
    final var body = response.getBody();
    assertThat(body).isNotNull();
    assertThat(body.hasNonNull("data")).isFalse();
    assertThat(body.path("error").path("message").asText()).isNotBlank();
  }
}
