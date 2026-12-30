package br.com.xpto.handler;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.xpto.shared.exception.InvalidReferenceException;
import br.com.xpto.shared.handler.GlobalExceptionHandler;
import br.com.xpto.shared.presentation.ApiResponse.FieldError;
import java.sql.SQLIntegrityConstraintViolationException;
import org.hibernate.exception.ConstraintViolationException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;

class GlobalExceptionHandlerTest {
  private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

  @Test
  @DisplayName("Should return 422 and the field that references a missing resource")
  void shouldHandleInvalidReference() {
    // Given
    final var message = "Vehicle with ID 99 was not found.";
    final var exception = new InvalidReferenceException("vehicleId", message);

    // When
    final var response = handler.handleInvalidReference(exception);

    // Then
    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.UNPROCESSABLE_ENTITY);
    final var body = response.getBody();
    assertThat(body).isNotNull();
    assertThat(body.data()).isNull();
    assertThat(body.error().message()).isEqualTo("Invalid reference.");
    assertThat(body.error().fields()).containsExactly(new FieldError("vehicleId", message));
    assertThat(body.error().timestamp()).isNotNull();
  }

  @Test
  void shouldHandleSpringDuplicateKey() {
    var response = handler.handleDataIntegrityViolation(new DuplicateKeyException("duplicate"));
    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
    assertThat(response.getBody().error().fields()).isNull();
    assertThat(response.getBody().error().message()).isEqualTo("A unique value is already in use.");
  }

  @Test
  void shouldRecognizeMySqlDuplicateEntry() {
    var cause = new SQLIntegrityConstraintViolationException("duplicate", "23000", 1062);
    var error = new DataIntegrityViolationException("insert failed", cause);
    assertThat(handler.handleDataIntegrityViolation(error).getStatusCode())
        .isEqualTo(HttpStatus.CONFLICT);
  }

  @ParameterizedTest
  @CsvSource({
    "1452, 23000, fk_user_id",
    "1048, 23000, email",
    "3819, HY000, chk_stock_item_total_non_neg"
  })
  @DisplayName(
      "Should return 500 without exposing foreign key, not-null or check constraint details")
  void shouldNotReportOtherConstraintsAsDuplicates(int code, String state, String constraint) {
    // Given
    final var sql = new SQLIntegrityConstraintViolationException("database details", state, code);
    final var cause = new ConstraintViolationException("insert failed", sql, constraint);
    final var exception = new DataIntegrityViolationException("insert failed", cause);

    // When
    final var response = handler.handleDataIntegrityViolation(exception);

    // Then
    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
    final var body = response.getBody();
    assertThat(body).isNotNull();
    assertThat(body.data()).isNull();
    assertThat(body.error().message()).isEqualTo("Internal server error.");
    assertThat(body.error().fields()).isNull();
    assertThat(body.error().timestamp()).isNotNull();
  }

  @ParameterizedTest
  @NullAndEmptySource
  @ValueSource(strings = {"PRIMARY", "user.uk_user_email", "user."})
  @DisplayName("Should return a generic 409 when the duplicate key cannot identify a request field")
  void shouldOmitUnrecognizedDuplicateKey(String constraint) {
    // Given
    final var sql = new SQLIntegrityConstraintViolationException("duplicate", "23000", 1062);
    final var cause = new ConstraintViolationException("insert failed", sql, constraint);
    final var exception = new DataIntegrityViolationException("insert failed", cause);

    // When
    final var response = handler.handleDataIntegrityViolation(exception);

    // Then
    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
    final var body = response.getBody();
    assertThat(body).isNotNull();
    assertThat(body.data()).isNull();
    assertThat(body.error().message()).isEqualTo("A unique value is already in use.");
    assertThat(body.error().fields()).isNull();
  }

  @ParameterizedTest
  @CsvSource({
    "user.cpf, cpf",
    "cnpj, cnpj",
    "user.email, email",
    "user.phone, phone",
    "stock_item.sku, sku"
  })
  void shouldMapDuplicateConstraintToRequestField(String constraint, String field) {
    var sql = new SQLIntegrityConstraintViolationException("duplicate", "23000", 1062);
    var cause = new ConstraintViolationException("insert failed", sql, constraint);
    var response =
        handler.handleDataIntegrityViolation(
            new DataIntegrityViolationException("insert failed", cause));

    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
    assertThat(response.getBody().error().fields())
        .singleElement()
        .satisfies(
            error -> {
              assertThat(error.field()).isEqualTo(field);
              assertThat(error.message())
                  .isEqualTo("The value provided for '%s' is already in use.".formatted(field));
            });
  }

  @Test
  void shouldOmitUnknownConstraintForH2Duplicate() {
    var sql = new SQLIntegrityConstraintViolationException("duplicate", "23505", 23505);
    var cause = new ConstraintViolationException("insert failed", sql, "PUBLIC.CONSTRAINT_INDEX_1");
    var response =
        handler.handleDataIntegrityViolation(
            new DataIntegrityViolationException("insert failed", cause));

    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
    assertThat(response.getBody().error().fields()).isNull();
  }
}
