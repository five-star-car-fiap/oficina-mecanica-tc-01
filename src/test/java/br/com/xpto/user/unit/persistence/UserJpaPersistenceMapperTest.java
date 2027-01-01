package br.com.xpto.user.unit.persistence;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.xpto.user.domain.Address;
import br.com.xpto.user.domain.Contact;
import br.com.xpto.user.domain.LoginUserDetails;
import br.com.xpto.user.domain.Role;
import br.com.xpto.user.domain.State;
import br.com.xpto.user.domain.User;
import br.com.xpto.user.persistence.UserJpaEntity;
import br.com.xpto.user.persistence.UserJpaPersistenceMapper;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

@DisplayName("UserJpaPersistenceMapper - Unit Tests")
class UserJpaPersistenceMapperTest {
  private final UserJpaPersistenceMapper mapper = new UserJpaPersistenceMapper();

  @Test
  @DisplayName("Should preserve document, contact, address, login, status, role and timestamps in both directions")
  void shouldMapUserAndEntity() {
    // Given
    final var created = LocalDateTime.of(2026, 1, 1, 10, 0);
    final var user =
        new User(
            42L,
            "Tony Stark Indústrias Ltda",
            null,
            "64257031000105",
            new Contact("4132340022"),
            new Address(
                "Avenida do Reator Arc",
                "85",
                "Sala 1",
                "80030000",
                "Centro Cívico",
                "Curitiba",
                State.PR),
            new LoginUserDetails("tony.stark@example.com", "Senha@123"),
            true,
            Role.ADMIN,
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
    assertThat(user.loginUserDetails()).isNull();
    assertThat(restored).usingRecursiveComparison().isEqualTo(entity);
  }

  @Test
  @DisplayName("Should map each UserJpaEntity in order and preserve page metadata")
  void shouldMapPage() {
    // Given
    final var pageable = PageRequest.of(1, 2, Sort.by("name"));
    final var first =
        new UserJpaEntity.Builder().id(7L).name("Steve Rogers").cpf("49628173022").build();
    final var second =
        new UserJpaEntity.Builder().id(3L).name("Tony Stark").cnpj("64257031000105").build();
    final var page = new PageImpl<>(List.of(first, second), pageable, 9);

    // When
    final var result = mapper.toDomain(page);

    // Then
    assertThat(result.getContent())
        .containsExactly(mapper.toDomain(first), mapper.toDomain(second));
    assertThat(result.getPageable()).isEqualTo(pageable);
    assertThat(result.getTotalElements()).isEqualTo(9);
  }
}
