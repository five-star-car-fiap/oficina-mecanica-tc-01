package br.com.xpto.handler;

import br.com.xpto.exception.ResourceNotFoundException;
import br.com.xpto.user.exception.InvalidUserIdException;
import java.sql.SQLException;
import java.util.List;
import org.springframework.context.MessageSourceResolvable;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.jdbc.support.SQLStateSQLExceptionTranslator;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.HandlerMethodValidationException;

@RestControllerAdvice
@Order(Ordered.LOWEST_PRECEDENCE)
public class GlobalExceptionHandler {

  private final SQLStateSQLExceptionTranslator sqlTranslator = new SQLStateSQLExceptionTranslator();

  @ExceptionHandler(ResourceNotFoundException.class)
  public ResponseEntity<ExceptionResponse> handleResourceNotFound(ResourceNotFoundException ex) {
    return ResponseEntity.status(HttpStatus.NOT_FOUND)
        .body(new ExceptionResponse(HttpStatus.NOT_FOUND, ex.getMessage()));
  }

  @ExceptionHandler(InvalidUserIdException.class)
  public ResponseEntity<ExceptionResponse> handleIllegalArgumentException(InvalidUserIdException ex) {
    return ResponseEntity.badRequest()
        .body(new ExceptionResponse(HttpStatus.BAD_REQUEST, ex.getMessage()));
  }

  @ExceptionHandler(DataIntegrityViolationException.class)
  public ResponseEntity<ExceptionResponse> handleDataIntegrityViolation(
      DataIntegrityViolationException ex) {
    if (ex.contains(DuplicateKeyException.class)
        || (ex.getMostSpecificCause() instanceof SQLException sql
            && sqlTranslator.translate("Persist record", null, sql)
                instanceof DuplicateKeyException)) {
      return ResponseEntity.status(HttpStatus.CONFLICT)
          .body(new ExceptionResponse(HttpStatus.CONFLICT, "A unique value is already in use."));
    }
    return internalServerError();
  }

  @ExceptionHandler(MethodArgumentNotValidException.class)
  public ResponseEntity<ExceptionResponse> handleArgumentNotValid(
      MethodArgumentNotValidException ex) {
    var validations =
        ex.getBindingResult().getAllErrors().stream()
            .map(error -> toValidationResponse(error, error.getObjectName()))
            .toList();
    return ResponseEntity.badRequest().body(ExceptionResponse.validationFailed(validations));
  }

  @ExceptionHandler(HandlerMethodValidationException.class)
  public ResponseEntity<ExceptionResponse> handleValidation(HandlerMethodValidationException ex) {
    if (ex.isForReturnValue()) {
      return internalServerError();
    }
    List<ValidationResponse> validations =
        ex.getParameterValidationResults().stream()
            .flatMap(result ->
                result.getResolvableErrors().stream()
                    .map(error ->
                        toValidationResponse(
                            error, result.getMethodParameter().getParameterName())))
            .toList();
    return ResponseEntity.badRequest().body(ExceptionResponse.validationFailed(validations));
  }

  private ValidationResponse toValidationResponse(MessageSourceResolvable error, String field) {
    String path = error instanceof FieldError fieldError ? fieldError.getField() : field;
    return new ValidationResponse(path, error.getDefaultMessage());
  }

  @ExceptionHandler(HttpMessageNotReadableException.class)
  public ResponseEntity<ExceptionResponse> handleUnreadableRequest(
      HttpMessageNotReadableException ex) {
    return ResponseEntity.badRequest()
        .body(new ExceptionResponse(HttpStatus.BAD_REQUEST, "Invalid request body."));
  }

  private ResponseEntity<ExceptionResponse> internalServerError() {
    ExceptionResponse response =
        new ExceptionResponse(
            HttpStatus.INTERNAL_SERVER_ERROR,
            "An unexpected error occurred. Please try again later.");
    return ResponseEntity.internalServerError().body(response);
  }
}
