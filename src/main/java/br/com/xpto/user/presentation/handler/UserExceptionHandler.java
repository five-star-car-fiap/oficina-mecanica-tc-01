package br.com.xpto.user.presentation.handler;

import br.com.xpto.handler.ExceptionResponse;
import br.com.xpto.handler.ValidationResponse;
import br.com.xpto.user.presentation.UserController;
import java.util.List;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MissingPathVariableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@RestControllerAdvice(assignableTypes = UserController.class)
@Order(Ordered.HIGHEST_PRECEDENCE)
public class UserExceptionHandler {

  @ExceptionHandler({MethodArgumentTypeMismatchException.class, MissingPathVariableException.class})
  public ResponseEntity<ExceptionResponse> handleInvalidUserId() {
    return invalidField("id", "User ID must be a valid integer.");
  }

  private ResponseEntity<ExceptionResponse> invalidField(String field, String message) {
    return ResponseEntity.badRequest()
        .body(ExceptionResponse.validationFailed(List.of(new ValidationResponse(field, message))));
  }
}
