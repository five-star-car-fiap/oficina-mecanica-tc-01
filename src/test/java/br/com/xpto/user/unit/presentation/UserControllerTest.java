package br.com.xpto.user.unit.presentation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.inOrder;

import br.com.xpto.user.application.CreateUserCommand;
import br.com.xpto.user.application.UserService;
import br.com.xpto.user.domain.User;
import br.com.xpto.user.presentation.CreateUserRequest;
import br.com.xpto.user.presentation.UserController;
import br.com.xpto.user.presentation.UserMapper;
import br.com.xpto.user.presentation.UserResponse;
import java.net.URI;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

@ExtendWith(MockitoExtension.class)
@DisplayName("UserController - Unit Tests")
class UserControllerTest {
  @Mock private UserService service;
  @Mock private UserMapper mapper;
  @InjectMocks private UserController controller;

  @Test
  @DisplayName("Should return 201 and use the persisted user ID in the Location header")
  void shouldCreateUser(@Mock CreateUserRequest request, @Mock CreateUserCommand command) {
    // Given
    final var user = new User.Builder().id(42L).build();
    final var expected =
        new UserResponse(42L, "Natasha Romanoff", "52998224725", null, null, null, null, null);
    given(mapper.toCommand(request)).willReturn(command);
    given(service.create(command)).willReturn(user);
    given(mapper.toResponse(user)).willReturn(expected);

    // When
    final var response = controller.create(request);

    // Then
    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
    assertThat(response.getHeaders().getLocation()).isEqualTo(URI.create("/v1/users/42"));
    final var body = response.getBody();
    assertThat(body).isNotNull();
    assertThat(body.error()).isNull();
    assertThat(body.data()).isSameAs(expected);

    final var order = inOrder(mapper, service);
    order.verify(mapper).toCommand(request);
    order.verify(service).create(command);
    order.verify(mapper).toResponse(user);
  }
}
