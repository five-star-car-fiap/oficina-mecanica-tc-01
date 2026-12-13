package br.com.xpto.user.exception;

public class InvalidUserIdException extends RuntimeException {
  public InvalidUserIdException(String message) {
    super(message);
  }
}
