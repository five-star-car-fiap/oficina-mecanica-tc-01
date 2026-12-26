package br.com.xpto.shared.handler;

import br.com.xpto.shared.exception.DuplicatedResourceException;
import br.com.xpto.shared.presentation.ApiResponse;
import br.com.xpto.user.exception.InvalidUserIdException;
import br.com.xpto.user.exception.UserNotFoundException;
import java.util.List;

import br.com.xpto.vehicle.exception.VehicleNotFoundException;
import org.apache.coyote.Response;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

  @ExceptionHandler(UserNotFoundException.class)
  public ResponseEntity<Object> handleUserNotFoundException(UserNotFoundException ex) {
    ExceptionResponse exceptionResponse =
        new ExceptionResponse(HttpStatus.NOT_FOUND, ex.getMessage());
    return new ResponseEntity<>(exceptionResponse, HttpStatus.NOT_FOUND);
  }

  @ExceptionHandler(InvalidUserIdException.class)
  public ResponseEntity<Object> handleIllegalArgumentException(InvalidUserIdException ex) {
    ExceptionResponse exceptionResponse =
        new ExceptionResponse(HttpStatus.BAD_REQUEST, ex.getMessage());
    return new ResponseEntity<>(exceptionResponse, HttpStatus.BAD_REQUEST);
  }

  @ExceptionHandler(MethodArgumentNotValidException.class)
  public ResponseEntity<ApiResponse<Void>> handleValidation(MethodArgumentNotValidException ex) {
    List<ApiResponse.FieldError> fields =
        ex.getBindingResult().getFieldErrors().stream()
            .map(err -> new ApiResponse.FieldError(err.getField(), err.getDefaultMessage()))
            .toList();

    return ResponseEntity.badRequest().body(ApiResponse.error("Invalid data", fields));
  }

  @ExceptionHandler(DuplicatedResourceException.class)
  public ResponseEntity<ApiResponse<Object>> handleDuplicatedResource(
      DuplicatedResourceException ex) {
    List<ApiResponse.FieldError> fields =
        ex.field() != null
            ? List.of(new ApiResponse.FieldError(ex.field(), ex.getMessage()))
            : List.of();

    return ResponseEntity.status(HttpStatus.CONFLICT)
        .body(ApiResponse.error("Failed to create", fields));
  }

  @ExceptionHandler(VehicleNotFoundException.class)
  public ResponseEntity<Object> handleVehicleNotFound(VehicleNotFoundException ex){
    ExceptionResponse exceptionResponse = new ExceptionResponse(HttpStatus.NOT_FOUND, ex.getMessage());
    return new ResponseEntity<>(exceptionResponse, HttpStatus.NOT_FOUND);
  }

}
