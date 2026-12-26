package br.com.xpto.user.unit.presentation;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.xpto.user.domain.State;
import br.com.xpto.user.domain.User;
import br.com.xpto.user.presentation.AddressRequest;
import br.com.xpto.user.presentation.ContactRequest;
import br.com.xpto.user.presentation.CreateUserRequest;
import br.com.xpto.user.presentation.UserMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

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
}
