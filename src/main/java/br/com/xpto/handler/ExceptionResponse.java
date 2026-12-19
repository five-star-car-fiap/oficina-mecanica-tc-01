package br.com.xpto.handler;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.http.HttpStatus;

public class ExceptionResponse {

  private final HttpStatus status;

  @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd HH:mm:ss")
  private final LocalDateTime timestamp;

  private final String message;

  @JsonInclude(JsonInclude.Include.NON_EMPTY)
  private final List<ValidationResponse> validations;

  public ExceptionResponse(HttpStatus status, String message) {
    this(status, message, LocalDateTime.now(), List.of());
  }

  public static ExceptionResponse validationFailed(List<ValidationResponse> validations) {
    return new ExceptionResponse(
        HttpStatus.BAD_REQUEST, "Validation failed.", LocalDateTime.now(), validations);
  }

  @JsonCreator
  private ExceptionResponse(
      @JsonProperty("status") HttpStatus status,
      @JsonProperty("message") String message,
      @JsonProperty("timestamp") LocalDateTime timestamp,
      @JsonProperty("validations") List<ValidationResponse> validations) {
    this.status = status;
    this.message = message;
    this.timestamp = timestamp;
    this.validations = validations == null ? List.of() : List.copyOf(validations);
  }

  public List<ValidationResponse> getValidations() {
    return validations;
  }

  public HttpStatus getStatus() {
    return status;
  }

  public LocalDateTime getTimestamp() {
    return timestamp;
  }

  public String getMessage() {
    return message;
  }
}
