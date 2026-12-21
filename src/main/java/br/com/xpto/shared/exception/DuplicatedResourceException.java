package br.com.xpto.shared.exception;

public class DuplicatedResourceException extends RuntimeException {

  private final String field;

  public DuplicatedResourceException(String field, String message) {
    super(message);
    this.field = field;
  }

  public String field() {
    return field;
  }
}
