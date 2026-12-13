package br.com.xpto.user.dto;

import br.com.xpto.user.exception.InvalidUserIdException;

public record UserIdRequest(long id) {
    public UserIdRequest {
        if (id <= 0) {
      throw new InvalidUserIdException("User ID must be positive.");
        }
    }
}
