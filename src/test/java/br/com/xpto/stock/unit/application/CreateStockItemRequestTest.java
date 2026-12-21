package br.com.xpto.stock.unit.application;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.xpto.stock.presentation.CreateStockItemRequest;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import java.math.BigDecimal;
import java.util.Set;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

@DisplayName("CreateStockItemRequest - Validation Tests")
class CreateStockItemRequestTest {

  private static ValidatorFactory validatorFactory;
  private static Validator validator;

  @BeforeAll
  static void setUpValidator() {
    validatorFactory = Validation.buildDefaultValidatorFactory();
    validator = validatorFactory.getValidator();
  }

  @AfterAll
  static void closeValidator() {
    validatorFactory.close();
  }

  private CreateStockItemRequest validRequest() {
    return new CreateStockItemRequest(
        "TECFIL-PSL55-PART",
        "Engine oil filter",
        "PART",
        "UNIT",
        new BigDecimal("0.000"),
        new BigDecimal("0.00"));
  }

  @Test
  @DisplayName("Should pass validation when all fields are valid")
  void shouldPassValidationForValidRequest() {
    // Given
    CreateStockItemRequest request = validRequest();

    // When
    Set<ConstraintViolation<CreateStockItemRequest>> violations = validator.validate(request);

    // Then
    assertThat(violations).isEmpty();
  }

  @ParameterizedTest
  @NullAndEmptySource
  @ValueSource(strings = {"   ", "\t\n"})
  @DisplayName("Should fail when SKU is null, empty, or blank")
  void shouldFailWhenSkuIsBlankOrNull(String invalidSku) {
    // Given
    CreateStockItemRequest request =
        new CreateStockItemRequest(
            invalidSku, "Engine oil filter", "PART", "UNIT", BigDecimal.ONE, BigDecimal.TEN);

    // When
    Set<ConstraintViolation<CreateStockItemRequest>> violations = validator.validate(request);

    // Then
    assertThat(violations).extracting(ConstraintViolation::getMessage).contains("SKU is required");
  }

  @Test
  @DisplayName("Should fail when SKU is shorter than minimum length")
  void shouldFailWhenSkuIsTooShort() {
    // Given
    CreateStockItemRequest request =
        new CreateStockItemRequest(
            "A-1", "Engine oil filter", "PART", "UNIT", BigDecimal.ONE, BigDecimal.TEN);

    // When
    Set<ConstraintViolation<CreateStockItemRequest>> violations = validator.validate(request);

    // Then
    assertThat(violations)
        .extracting(ConstraintViolation::getMessage)
        .contains("SKU must be between 5 and 40 characters");
  }

  @Test
  @DisplayName("Should fail when SKU exceeds maximum length of 40 characters")
  void shouldFailWhenSkuExceedsMaxLength() {
    // Given
    String sku41 = "A-" + "B".repeat(32) + "-SUPPLY";
    assertThat(sku41).hasSize(41);

    CreateStockItemRequest request =
        new CreateStockItemRequest(
            sku41, "Engine oil filter", "SUPPLY", "UNIT", BigDecimal.ONE, BigDecimal.TEN);

    // When
    Set<ConstraintViolation<CreateStockItemRequest>> violations = validator.validate(request);

    // Then
    assertThat(violations)
        .extracting(ConstraintViolation::getMessage)
        .contains("SKU must be between 5 and 40 characters");
  }

  @ParameterizedTest
  @ValueSource(strings = {"TECFIL-PSL55-PAR", "tecfil-psl55-part", "TECFIL_PSL55_PART"})
  @DisplayName("Should fail when SKU does not follow the MANUFACTURER-CODE-(PART|SUPPLY) pattern")
  void shouldFailWhenSkuDoesNotMatchPattern(String invalidSku) {
    // Given
    CreateStockItemRequest request =
        new CreateStockItemRequest(
            invalidSku, "Engine oil filter", "PART", "UNIT", BigDecimal.ONE, BigDecimal.TEN);

    // When
    Set<ConstraintViolation<CreateStockItemRequest>> violations = validator.validate(request);

    // Then
    assertThat(violations)
        .extracting(ConstraintViolation::getMessage)
        .contains("SKU must follow the MANUFACTURER-CODE-(PART|SUPPLY) pattern");
  }

  @ParameterizedTest
  @NullAndEmptySource
  @ValueSource(strings = {"   "})
  @DisplayName("Should fail when name is null, empty, or blank")
  void shouldFailWhenNameIsBlank(String invalidName) {
    // Given
    CreateStockItemRequest request =
        new CreateStockItemRequest(
            "TECFIL-PSL55-PART", invalidName, "PART", "UNIT", BigDecimal.ONE, BigDecimal.TEN);

    // When
    Set<ConstraintViolation<CreateStockItemRequest>> violations = validator.validate(request);

    // Then
    assertThat(violations)
        .singleElement()
        .satisfies(violation -> {
          assertThat(violation.getPropertyPath().toString()).isEqualTo("name");
          assertThat(violation.getMessage()).isEqualTo("Name is required");
        });
  }

  @Test
  @DisplayName("Should fail when stock item type or measure unit is blank")
  void shouldFailWhenTypeOrMeasureUnitAreBlank() {
    // Given
    CreateStockItemRequest request =
        new CreateStockItemRequest(
            "TECFIL-PSL55-PART", "Engine oil filter", " ", "", BigDecimal.ONE, BigDecimal.TEN);

    // When
    Set<ConstraintViolation<CreateStockItemRequest>> violations = validator.validate(request);

    // Then
    assertThat(violations)
        .hasSize(2)
        .anySatisfy(v -> {
          assertThat(v.getPropertyPath().toString()).isEqualTo("stockItemType");
          assertThat(v.getMessage()).isEqualTo("Stock item type is required");
        })
        .anySatisfy(v -> {
          assertThat(v.getPropertyPath().toString()).isEqualTo("stockItemMeasureUnit");
          assertThat(v.getMessage()).isEqualTo("Stock item measure unit is required");
        });
  }

  @Test
  @DisplayName("Should fail when total balance is null or negative")
  void shouldFailWhenTotalBalanceIsNullOrNegative() {
    // Given
    CreateStockItemRequest nullBalance =
        new CreateStockItemRequest(
            "TECFIL-PSL55-PART", "Engine oil filter", "PART", "UNIT", null, BigDecimal.TEN);
    CreateStockItemRequest negativeBalance =
        new CreateStockItemRequest(
            "TECFIL-PSL55-PART",
            "Engine oil filter",
            "PART",
            "UNIT",
            new BigDecimal("-0.001"),
            BigDecimal.TEN);

    // When
    Set<ConstraintViolation<CreateStockItemRequest>> nullViolations =
        validator.validate(nullBalance);
    Set<ConstraintViolation<CreateStockItemRequest>> negViolations =
        validator.validate(negativeBalance);

    // Then
    assertThat(nullViolations)
        .singleElement()
        .extracting(ConstraintViolation::getMessage)
        .isEqualTo("Total balance is required");
    assertThat(negViolations)
        .singleElement()
        .extracting(ConstraintViolation::getMessage)
        .isEqualTo("Total balance must be greater than or equal to 0.000");
  }

  @Test
  @DisplayName("Should fail when unit price is null or negative")
  void shouldFailWhenUnitPriceIsNullOrNegative() {
    // Given
    CreateStockItemRequest nullPrice =
        new CreateStockItemRequest(
            "TECFIL-PSL55-PART", "Engine oil filter", "PART", "UNIT", BigDecimal.ONE, null);
    CreateStockItemRequest negativePrice =
        new CreateStockItemRequest(
            "TECFIL-PSL55-PART",
            "Engine oil filter",
            "PART",
            "UNIT",
            BigDecimal.ONE,
            new BigDecimal("-0.01"));

    // When
    Set<ConstraintViolation<CreateStockItemRequest>> nullViolations = validator.validate(nullPrice);
    Set<ConstraintViolation<CreateStockItemRequest>> negViolations =
        validator.validate(negativePrice);

    // Then
    assertThat(nullViolations)
        .singleElement()
        .extracting(ConstraintViolation::getMessage)
        .isEqualTo("Unit price is required");
    assertThat(negViolations)
        .singleElement()
        .extracting(ConstraintViolation::getMessage)
        .isEqualTo("Unit price must be greater than or equal to 0.00");
  }
}
