package br.com.xpto.shared.presentation.handler;

import br.com.xpto.user.exception.InvalidUserIdException;
import br.com.xpto.user.exception.UserNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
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
}
