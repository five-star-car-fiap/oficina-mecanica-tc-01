package br.com.xpto.user.unit.persistence;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.xpto.user.domain.Address;
import br.com.xpto.user.domain.Contact;
import br.com.xpto.user.domain.State;
import br.com.xpto.user.domain.User;
import br.com.xpto.user.persistence.UserJpaEntity;
import br.com.xpto.user.persistence.UserJpaPersistenceMapper;
import java.time.LocalDateTime;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("UserJpaPersistenceMapper - Unit Tests")
class UserJpaPersistenceMapperTest {
  private final UserJpaPersistenceMapper mapper = new UserJpaPersistenceMapper();

  @Test
  @DisplayName("Should preserve document, contact, address and timestamps in both directions")
  void shouldMapUserAndEntity() {
    // Given
    final var created = LocalDateTime.of(2026, 1, 1, 10, 0);
    final var user =
        new User(
            42L,
            "Tony Stark Indústrias Ltda",
            null,
            "64257031000105",
            new Contact("4132340022", "tony.stark@example.com"),
            new Address(
                "Avenida do Reator Arc",
                "85",
                "Sala 1",
                "80030000",
                "Centro Cívico",
                "Curitiba",
                State.PR),
            created,
            created.plusDays(1));

    // When
    final var entity = mapper.toEntity(user);
    final var restored = mapper.toDomain(entity);

    // Then
    assertThat(entity).usingRecursiveComparison().isEqualTo(user);
    assertThat(restored).isEqualTo(user);
  }

  @Test
  @DisplayName("Should preserve null embedded fields when reading and writing a user")
  void shouldPreserveMissingDetails() {
    // Given
    final var entity = new UserJpaEntity.Builder().id(1L).cpf("52998224725").build();

    // When
    final var user = mapper.toDomain(entity);
    final var restored = mapper.toEntity(user);

    // Then
    assertThat(user.contact()).isNull();
    assertThat(user.address()).isNull();
    assertThat(restored).usingRecursiveComparison().isEqualTo(entity);
  }
}
