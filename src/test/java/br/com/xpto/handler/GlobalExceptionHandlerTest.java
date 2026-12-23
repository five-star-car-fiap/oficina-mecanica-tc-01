package br.com.xpto.handler;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.xpto.shared.handler.GlobalExceptionHandler;
import java.sql.SQLIntegrityConstraintViolationException;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;

class GlobalExceptionHandlerTest {
  private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

  @Test
  void shouldHandleSpringDuplicateKey() {
    var response = handler.handleDataIntegrityViolation(new DuplicateKeyException("duplicate"));
    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
    assertThat(response.getBody().error().timestamp()).isNotNull();
    assertThat(response.getBody().error().message()).isEqualTo("A unique value is already in use.");
  }

  @Test
  void shouldRecognizeMySqlDuplicateEntry() {
    var cause = new SQLIntegrityConstraintViolationException("duplicate", "23000", 1062);
    var error = new DataIntegrityViolationException("insert failed", cause);
    assertThat(handler.handleDataIntegrityViolation(error).getStatusCode())
        .isEqualTo(HttpStatus.CONFLICT);
  }

  @Test
  void shouldNotReportForeignKeyViolationAsDuplicate() {
    var cause = new SQLIntegrityConstraintViolationException("foreign key", "23000", 1452);
    var error = new DataIntegrityViolationException("insert failed", cause);
    var response = handler.handleDataIntegrityViolation(error);
    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
    assertThat(response.getBody().error().message()).doesNotContain("foreign key");
  }
}
