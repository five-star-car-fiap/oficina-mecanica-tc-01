package br.com.xpto.servicecatalog.unit.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import br.com.xpto.servicecatalog.domain.ServiceCatalogItem;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

@DisplayName("Service catalog item")
class ServiceCatalogItemTest {

  private static final LocalDateTime CREATED_AT = LocalDateTime.of(2026, 12, 29, 12, 0);

  @ParameterizedTest
  @ValueSource(strings = {"0", "9999999999.99"})
  @DisplayName("Should accept the maximum name length and the price boundaries")
  void shouldAcceptBoundaries(BigDecimal unitPrice) {
    // Given
    var name = "a".repeat(255);

    // When
    var item = ServiceCatalogItem.createNew(name, unitPrice, CREATED_AT);

    // Then
    assertThat(item.id()).isNull();
    assertThat(item.name()).isEqualTo(name);
    assertThat(item.unitPrice()).isEqualByComparingTo(unitPrice);
    assertThat(item.createdAt()).isEqualTo(CREATED_AT);
    assertThat(item.updatedAt()).isNull();
  }

  @ParameterizedTest
  @NullAndEmptySource
  @ValueSource(strings = {"   ", "\u2003"})
  @DisplayName("Should reject a missing or blank name")
  void shouldRejectBlankName(String name) {
    assertThatThrownBy(() -> ServiceCatalogItem.createNew(name, BigDecimal.ONE, CREATED_AT))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessage("Name is required");
  }

  @Test
  @DisplayName("Should reject a name longer than 255 characters")
  void shouldRejectLongName() {
    // Given
    var name = "a".repeat(256);

    // When / Then
    assertThatThrownBy(() -> ServiceCatalogItem.createNew(name, BigDecimal.ONE, CREATED_AT))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessage("Name must have at most 255 characters");
  }

  @ParameterizedTest
  @NullSource
  @ValueSource(strings = {"-0.01", "10000000000.00", "0.001"})
  @DisplayName("Should reject a missing, negative or out-of-range unit price")
  void shouldRejectInvalidUnitPrice(BigDecimal unitPrice) {
    assertThatThrownBy(() -> ServiceCatalogItem.createNew("Alignment", unitPrice, CREATED_AT))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessageContaining("Unit price");
  }
}
