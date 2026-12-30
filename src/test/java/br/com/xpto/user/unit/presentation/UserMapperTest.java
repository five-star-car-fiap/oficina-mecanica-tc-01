package br.com.xpto.user.unit.presentation;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.xpto.user.domain.State;
import br.com.xpto.user.domain.User;
import br.com.xpto.user.presentation.AddressRequest;
import br.com.xpto.user.presentation.ContactRequest;
import br.com.xpto.user.presentation.CreateUserRequest;
import br.com.xpto.user.presentation.UserMapper;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

@DisplayName("UserMapper - Unit Tests")
class UserMapperTest {
  private final UserMapper mapper = new UserMapper();

  @Test
  @DisplayName("Should map all request fields to the creation command")
  void shouldMapRequestToCommand() {
    // Given
    final var request =
        new CreateUserRequest(
            "Natasha Romanoff",
            "52998224725",
            null,
            new ContactRequest("11987654321", "natasha.romanoff@example.com"),
            new AddressRequest(
                "Avenida dos Vingadores",
                "616",
                "Torre dos Vingadores",
                "05417000",
                "Pinheiros",
                "São Paulo",
                State.SP));

    // When
    final var command = mapper.toCommand(request);

    // Then
    assertThat(command).usingRecursiveComparison().isEqualTo(request);
  }

  @Test
  @DisplayName("Should preserve absent contact and address in the response")
  void shouldMapMissingDetails() {
    // Given
    final var user =
        new User.Builder().id(1L).name("Tony Stark Indústrias Ltda").cnpj("64257031000105").build();

    // When
    final var response = mapper.toResponse(user);

    // Then
    assertThat(response).usingRecursiveComparison().isEqualTo(user);
  }

  @Test
  @DisplayName("Should map each User in order and preserve page metadata")
  void shouldMapPage() {
    // Given
    final var pageable = PageRequest.of(1, 2, Sort.by("name"));
    final var first =
        new User.Builder().id(7L).name("Steve Rogers").cpf("49628173022").build();
    final var second =
        new User.Builder().id(3L).name("Tony Stark").cnpj("64257031000105").build();
    final var page = new PageImpl<>(List.of(first, second), pageable, 9);

    // When
    final var result = mapper.toResponse(page);

    // Then
    assertThat(result.getContent())
        .containsExactly(mapper.toResponse(first), mapper.toResponse(second));
    assertThat(result.getPageable()).isEqualTo(pageable);
    assertThat(result.getTotalElements()).isEqualTo(9);
  }
}
