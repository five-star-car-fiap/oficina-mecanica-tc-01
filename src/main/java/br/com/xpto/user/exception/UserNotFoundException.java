package br.com.xpto.user.exception;

public class UserNotFoundException extends RuntimeException {
    public UserNotFoundException(long id) {
        super("User with ID %d was not found.".formatted(id));
    }
}
