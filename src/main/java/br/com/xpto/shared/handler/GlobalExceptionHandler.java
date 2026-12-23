package br.com.xpto.shared.handler;

import br.com.xpto.shared.exception.DuplicatedResourceException;
import br.com.xpto.shared.exception.ResourceNotFoundException;
import br.com.xpto.shared.presentation.ApiResponse;
import com.fasterxml.jackson.core.JsonParseException;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.exc.InvalidFormatException;
import com.fasterxml.jackson.databind.exc.MismatchedInputException;
import java.sql.SQLException;
import java.util.List;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.jdbc.support.SQLStateSQLExceptionTranslator;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@RestControllerAdvice
public class GlobalExceptionHandler {

  private final SQLStateSQLExceptionTranslator sqlTranslator = new SQLStateSQLExceptionTranslator();
  private static final String DUPLICATE_MESSAGE = "A unique value is already in use.";

  @ExceptionHandler(MethodArgumentNotValidException.class)
  public ResponseEntity<ApiResponse<Void>> handleValidation(MethodArgumentNotValidException ex) {
    List<ApiResponse.FieldError> fields =
        ex.getBindingResult().getFieldErrors().stream()
            .map(err -> new ApiResponse.FieldError(err.getField(), err.getDefaultMessage()))
            .toList();

    return ResponseEntity.badRequest().body(ApiResponse.error("Invalid data.", fields));
  }

  @ExceptionHandler(DuplicatedResourceException.class)
  public ResponseEntity<ApiResponse<Object>> handleDuplicatedResource(
      DuplicatedResourceException ex) {
    List<ApiResponse.FieldError> fields =
        ex.field() != null
            ? List.of(new ApiResponse.FieldError(ex.field(), ex.getMessage()))
            : List.of();

    return ResponseEntity.status(HttpStatus.CONFLICT)
        .body(ApiResponse.error("Resource already exists.", fields));
  }

  @ExceptionHandler(HandlerMethodValidationException.class)
  public ResponseEntity<ApiResponse<Void>> handleMethodValidation(
      HandlerMethodValidationException ex) {
    if (ex.isForReturnValue()) {
      return ResponseEntity.internalServerError().body(ApiResponse.error("Internal server error."));
    }

    List<ApiResponse.FieldError> fields =
        ex.getParameterValidationResults().stream()
            .flatMap(result -> {
              String field = result.getMethodParameter().getParameterName();
              return result.getResolvableErrors().stream()
                  .map(error -> new ApiResponse.FieldError(field, error.getDefaultMessage()));
            })
            .toList();

    return ResponseEntity.badRequest().body(ApiResponse.error("Invalid data.", fields));
  }

  @ExceptionHandler(ResourceNotFoundException.class)
  public ResponseEntity<ApiResponse<Object>> handleResourceNotFound(ResourceNotFoundException ex) {
    return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ApiResponse.error(ex.getMessage()));
  }

  @ExceptionHandler(MethodArgumentTypeMismatchException.class)
  public ResponseEntity<ApiResponse<Object>> handleTypeMismatch(
      MethodArgumentTypeMismatchException ex) {
    ApiResponse.FieldError fieldError =
        new ApiResponse.FieldError(ex.getName(), "Invalid parameter type.");

    return ResponseEntity.badRequest()
        .body(ApiResponse.error("Invalid parameter.", List.of(fieldError)));
  }

  @ExceptionHandler(HttpMessageNotReadableException.class)
  public ResponseEntity<ApiResponse<Object>> handleHttpMessageNotReadable(
      HttpMessageNotReadableException ex) {
    ApiResponse<Object> response =
        switch (ex.getMostSpecificCause()) {
          case JsonParseException error -> buildJsonParseResponse(error);

          case InvalidFormatException error -> buildInvalidFormatResponse(error);

          case MismatchedInputException error -> buildMismatchedInputResponse(error);

          default -> ApiResponse.error("Malformed or unreadable JSON request body.");
        };
    return ResponseEntity.badRequest().body(response);
  }

  @ExceptionHandler(DataIntegrityViolationException.class)
  public ResponseEntity<ApiResponse<Void>> handleDataIntegrityViolation(
      DataIntegrityViolationException ex) {
    if (ex instanceof DuplicateKeyException
        || (ex.getMostSpecificCause() instanceof SQLException sql
            && sqlTranslator.translate("Persist record", null, sql) instanceof DuplicateKeyException)) {
      return ResponseEntity.status(HttpStatus.CONFLICT).body(ApiResponse.error(DUPLICATE_MESSAGE));
    }
    return ResponseEntity.internalServerError().body(ApiResponse.error("Internal server error."));
  }

  private ApiResponse<Object> buildJsonParseResponse(JsonParseException ex) {
    var location = ex.getLocation();

    return ApiResponse.error(
        "JSON syntax error at line %d, column %d."
            .formatted(location.getLineNr(), location.getColumnNr()));
  }

  private ApiResponse<Object> buildInvalidFormatResponse(InvalidFormatException ex) {
    String field = extractFieldPath(ex.getPath());
    List<ApiResponse.FieldError> fieldErrors =
        List.of(new ApiResponse.FieldError(field, "Invalid value %s.".formatted(ex.getValue())));
    return ApiResponse.error("Invalid request body.", fieldErrors);
  }

  private ApiResponse<Object> buildMismatchedInputResponse(MismatchedInputException ex) {
    String field = extractFieldPath(ex.getPath());
    if (field.isEmpty()) {
      return ApiResponse.error("Invalid JSON structure for the expected payload.");
    }

    return ApiResponse.error(
        "Invalid request body.",
        List.of(new ApiResponse.FieldError(field, "Missing or invalid value.")));
  }

  private String extractFieldPath(List<JsonMappingException.Reference> path) {
    return path.stream()
        .map(ref -> ref.getFieldName())
        .filter(name -> name != null)
        .reduce((first, second) -> second)
        .orElse("");
  }
}
