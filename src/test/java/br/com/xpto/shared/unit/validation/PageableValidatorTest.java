package br.com.xpto.shared.unit.validation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.params.provider.Arguments.arguments;

import br.com.xpto.shared.validation.ValidPageable;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.ValidatorFactory;
import jakarta.validation.executable.ExecutableValidator;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

@DisplayName("PageableValidator - Unit Tests")
class PageableValidatorTest {

  private static ValidatorFactory factory;
  private static ExecutableValidator validator;

  @BeforeAll
  static void setUpValidator() {
    factory = Validation.buildDefaultValidatorFactory();
    validator = factory.getValidator().forExecutables();
  }

  @AfterAll
  static void closeValidator() {
    factory.close();
  }

  static Stream<Arguments> validPages() {
    return Stream.of(
        arguments("defaults", null),
        arguments("defaults", PageRequest.of(0, 50)),
        arguments("custom", PageRequest.of(1, 5, Sort.by("name"))),
        arguments(
            "custom",
            PageRequest.of(0, 10, Sort.by(Sort.Order.asc("name"), Sort.Order.desc("id")))));
  }

  @ParameterizedTest
  @MethodSource("validPages")
  @DisplayName("Should accept null, unsorted pages and allowed sort fields within the limit")
  void shouldAcceptValidPage(String method, Pageable pageable) throws NoSuchMethodException {
    // Given
    final var query = new Query();
    final var target = Query.class.getDeclaredMethod(method, Pageable.class);

    // When
    final var violations = validator.validateParameters(query, target, new Object[] {pageable});

    // Then
    assertThat(violations).isEmpty();
  }

  static Stream<Arguments> invalidPages() {
    return Stream.of(
        arguments("defaults", PageRequest.of(0, 51), "Page size must not exceed 50 items."),
        arguments("defaults", PageRequest.of(0, 10, Sort.by("id")), "Sorting is not allowed."),
        arguments("custom", PageRequest.of(0, 11, Sort.by("name")),
            "Page size must not exceed 10 items."),
        arguments("custom", PageRequest.of(0, 5, Sort.by("cpf")),
            "Invalid sort field 'cpf'. Allowed fields are: name, id."),
        arguments("custom", PageRequest.of(0, 5, Sort.by("id", "contact.email")),
            "Invalid sort field 'contact.email'. Allowed fields are: name, id."),
        arguments("custom", PageRequest.of(0, 5, Sort.by("{maxSize}")),
            "Invalid sort field '{maxSize}'. Allowed fields are: name, id."));
  }

  @ParameterizedTest
  @MethodSource("invalidPages")
  @DisplayName("Should reject oversized pages or any sort field outside the configured set")
  void shouldRejectInvalidPage(String method, Pageable pageable, String message)
      throws NoSuchMethodException {
    // Given
    final var query = new Query();
    final var target = Query.class.getDeclaredMethod(method, Pageable.class);

    // When
    final var violations = validator.validateParameters(query, target, new Object[] {pageable});

    // Then
    assertThat(violations)
        .extracting(ConstraintViolation::getMessage)
        .containsExactly(message);
  }

  private static class Query {
    void defaults(@ValidPageable Pageable pageable) {}

    void custom(@ValidPageable(maxSize = 10, allowedSortFields = {"name", "id"}) Pageable pageable) {}
  }
}
