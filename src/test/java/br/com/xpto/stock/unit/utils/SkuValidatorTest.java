package br.com.xpto.stock.unit.utils;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import br.com.xpto.stock.utils.SkuValidator;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

@DisplayName("SkuValidator - Unit Tests")
class SkuValidatorTest {

  @ParameterizedTest
  @ValueSource(
      strings = {
        "TECFIL-PSL55-PART",
        "BOSCH-F026407222-SUPPLY",
        "A-1-PART",
        "MFG-CAT-SUB-01-SUPPLY"
      })
  @DisplayName("Should return normalized SKU when input is valid")
  void shouldReturnNormalizedSkuWhenValid(String validSku) {
    // Given / When
    String result = SkuValidator.validate(validSku);

    // Then
    assertThat(result).isEqualTo(validSku);
  }

  @Test
  @DisplayName("Should trim leading and trailing whitespace from SKU")
  void shouldTrimLeadingAndTrailingWhitespace() {
    // Given
    String rawSku = "  TECFIL-PSL55-PART  ";

    // When
    String result = SkuValidator.validate(rawSku);

    // Then
    assertThat(result).isEqualTo("TECFIL-PSL55-PART");
  }

  @Test
  @DisplayName("Should accept SKU at maximum length of 40 characters")
  void shouldAcceptSkuAtMaximumLengthOf40() {
    // Given
    String sku40 = "A-" + "B".repeat(31) + "-SUPPLY";
    assertThat(sku40).hasSize(40);

    // When
    String result = SkuValidator.validate(sku40);

    // Then
    assertThat(result).isEqualTo(sku40);
  }

  @ParameterizedTest
  @NullAndEmptySource
  @ValueSource(strings = {"   ", "\t\n"})
  @DisplayName("Should throw IllegalArgumentException when SKU is null or blank")
  void shouldThrowWhenNullOrBlank(String blankSku) {
    // Given / When / Then
    assertThatThrownBy(() -> SkuValidator.validate(blankSku))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessage("SKU is required");
  }

  @ParameterizedTest
  @ValueSource(strings = {"A-1", "1234"})
  @DisplayName("Should throw IllegalArgumentException when SKU length is less than 5")
  void shouldThrowWhenLengthIsLessThan5(String shortSku) {
    // Given / When / Then
    assertThatThrownBy(() -> SkuValidator.validate(shortSku))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessage("SKU must be between 5 and 40 characters");
  }

  @Test
  @DisplayName("Should throw IllegalArgumentException when SKU length exceeds 40 characters")
  void shouldThrowWhenLengthExceeds40() {
    // Given
    String sku41 = "A-" + "B".repeat(32) + "-SUPPLY";
    assertThat(sku41).hasSize(41);

    // When / Then
    assertThatThrownBy(() -> SkuValidator.validate(sku41))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessage("SKU must be between 5 and 40 characters");
  }

  @ParameterizedTest
  @ValueSource(
      strings = {
        "TECFIL-PSL55-PAR",
        "TECFIL-PSL55-ITEM",
        "TECFIL-PSL55",
        "tecfil-psl55-part",
        "-TECFIL-PSL55-PART",
        "TECFIL--PSL55-PART",
        "TECFIL PSL55-PART"
      })
  @DisplayName("Should throw IllegalArgumentException when SKU does not match pattern")
  void shouldThrowWhenPatternDoesNotMatch(String invalidSku) {
    // Given / When / Then
    assertThatThrownBy(() -> SkuValidator.validate(invalidSku))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessage("SKU must follow the MANUFACTURER-CODE-(PART|SUPPLY) pattern");
  }
}
