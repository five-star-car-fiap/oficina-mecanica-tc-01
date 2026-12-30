package br.com.xpto.user.unit.presentation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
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
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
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

  @Test
  @DisplayName("Should forward pagination and sorting and return the mapped page")
  void shouldListUsers() {
    // Given
    final var pageable = PageRequest.of(2, 50, Sort.by("name", "id"));
    final var users = Page.<User>empty(pageable);
    final var responses = Page.<UserResponse>empty(pageable);
    given(service.listAll(pageable)).willReturn(users);
    given(mapper.toResponse(users)).willReturn(responses);

    // When
    final var response = controller.listAll(pageable);

    // Then
    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
    final var body = response.getBody();
    assertThat(body).isNotNull();
    assertThat(body.error()).isNull();
    assertThat(body.data()).isSameAs(responses);
    final var order = inOrder(service, mapper);
    order.verify(service).listAll(pageable);
    order.verify(mapper).toResponse(users);
  }

  @Test
  @DisplayName("Should forward the user ID for deletion and return 204 without a body")
  void shouldDeleteUser() {
    // Given
    final var id = 42L;

    // When
    final var response = controller.delete(id);

    // Then
    then(service).should().delete(id);
    assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
    assertThat(response.getBody()).isNull();
  }
}
