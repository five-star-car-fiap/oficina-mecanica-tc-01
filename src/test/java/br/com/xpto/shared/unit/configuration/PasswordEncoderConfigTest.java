package br.com.xpto.shared.unit.configuration;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.xpto.shared.configuration.PasswordEncoderConfig;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;

@DisplayName("PasswordEncoderConfig - Unit Tests")
class PasswordEncoderConfigTest {
  private final PasswordEncoder encoder = new PasswordEncoderConfig().passwordEncoder();

  @Test
  @DisplayName("Should hash with BCrypt and match only the original password")
  void shouldHashAndMatchPassword() {
    // Given
    final var password = "Senha@123";

    // When
    final var hash = encoder.encode(password);

    // Then
    assertThat(hash).startsWith("$2a$10$").hasSize(60);
    assertThat(encoder.matches(password, hash)).isTrue();
    assertThat(encoder.matches("Outra@123", hash)).isFalse();
  }

  @Test
  @DisplayName("Should generate different hashes for the same password")
  void shouldUseRandomSalt() {
    // Given
    final var password = "Senha@123";

    // When
    final var first = encoder.encode(password);
    final var second = encoder.encode(password);

    // Then
    assertThat(first).isNotEqualTo(second);
    assertThat(encoder.matches(password, first)).isTrue();
    assertThat(encoder.matches(password, second)).isTrue();
  }
}
