package br.com.xpto.user.presentation;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.nio.charset.StandardCharsets;

public record LoginRequest(
    @NotBlank(message = "Email is required.")
        @Email(message = "Invalid email.")
        @Size(max = 255, message = "Email must not exceed 255 characters.")
        String email,
    @NotBlank(message = "Password is required.")
        @Size(min = 8, message = "Password must have at least 8 characters.")
        @Size(max = 72, message = "Password must not exceed 72 characters.")
        @Pattern(
            regexp = "^(?=.*\\p{L})(?=.*[0-9])(?=.*[^\\p{L}\\p{M}\\p{N}\\s]).*$",
            message =
                "Password must contain at least one letter, one number and one special character.")
        String password) {

  private static final int BCRYPT_MAX_BYTES = 72;

  /** BCrypt limits bytes, not characters: an accented letter takes more than one byte. */
  @AssertTrue(message = "Password is too long. Use fewer accented or special characters.")
  public boolean isPasswordWithinByteLimit() {
    return password == null
        || password.length() > BCRYPT_MAX_BYTES // already reported by @Size
        || password.getBytes(StandardCharsets.UTF_8).length <= BCRYPT_MAX_BYTES;
  }
}
