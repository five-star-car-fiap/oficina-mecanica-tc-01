package br.com.xpto.user.unit.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.catchThrowable;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.inOrder;

import br.com.xpto.shared.exception.ImmutableFieldException;
import br.com.xpto.shared.exception.ResourceNotFoundException;
import br.com.xpto.user.application.CreateUserCommand;
import br.com.xpto.user.application.UpdateUserCommand;
import br.com.xpto.user.application.UserService;
import br.com.xpto.user.domain.Address;
import br.com.xpto.user.domain.Contact;
import br.com.xpto.user.domain.LoginUserDetails;
import br.com.xpto.user.domain.Role;
import br.com.xpto.user.domain.State;
import br.com.xpto.user.domain.User;
import br.com.xpto.user.persistence.UserJpaEntity;
import br.com.xpto.user.persistence.UserJpaPersistenceMapper;
import br.com.xpto.user.persistence.UserJpaRepository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;

@ExtendWith(MockitoExtension.class)
@DisplayName("UserService - Unit Tests")
class UserServiceTest {
  @Mock private UserJpaRepository repository;
  @Mock private UserJpaPersistenceMapper persistenceMapper;
  @Mock private PasswordEncoder passwordEncoder;
  @InjectMocks private UserService service;

  @Test
  @DisplayName("Should hash the password, save the new user and return the persisted user")
  void shouldCreateAndPersistUser() {
    // Given
    final var command =
        new CreateUserCommand(
            "Natasha Romanoff",
            "52998224725",
            null,
            new Contact("11987654321"),
            new Address(
                "Avenida dos Vingadores",
                "616",
                null,
                "05417000",
                "Pinheiros",
                "São Paulo",
                State.SP),
            new LoginUserDetails("natasha.romanoff@example.com", "Senha@123"));
    final var entity = new UserJpaEntity.Builder().build();
    final var saved = new UserJpaEntity.Builder().id(1L).build();
    final var expected = new User.Builder().id(1L).build();
    given(persistenceMapper.toEntity(any(User.class))).willReturn(entity);
    given(passwordEncoder.encode("Senha@123")).willReturn("hashed-password");
    given(repository.save(entity)).willReturn(saved);
    given(persistenceMapper.toDomain(saved)).willReturn(expected);

    // When
    final var result = service.create(command);

    // Then
    final var order = inOrder(persistenceMapper, repository);
    final var captor = ArgumentCaptor.forClass(User.class);
    order.verify(persistenceMapper).toEntity(captor.capture());
    order.verify(repository).save(entity);
    order.verify(persistenceMapper).toDomain(saved);
    final var user = captor.getValue();
    assertThat(user.id()).isNull();
    assertThat(user.name()).isEqualTo(command.name());
    assertThat(user.cpf()).isEqualTo(command.cpf());
    assertThat(user.cnpj()).isNull();
    assertThat(user.contact()).isEqualTo(command.contact());
    assertThat(user.address()).isEqualTo(command.address());
    assertThat(user.loginUserDetails())
        .isEqualTo(new LoginUserDetails("natasha.romanoff@example.com", "hashed-password"));
    assertThat(user.active()).isTrue();
    assertThat(user.role()).isEqualTo(Role.CUSTOMER);
    assertThat(result).isSameAs(expected);
  }

  @Test
  @DisplayName("Should map the user found by ID")
  void shouldFindUserById() {
    // Given
    final var id = 1L;
    final var entity = new UserJpaEntity.Builder().id(1L).build();
    final var expected = new User.Builder().id(1L).build();
    given(repository.findById(id)).willReturn(Optional.of(entity));
    given(persistenceMapper.toDomain(entity)).willReturn(expected);

    // When
    final var result = service.getUserById(id);

    // Then
    assertThat(result).isSameAs(expected);
    then(persistenceMapper).should().toDomain(entity);
  }

  @Test
  @DisplayName("Should throw when no user matches the ID")
  void shouldFailWhenIdDoesNotExist() {
    // Given
    final var id = 1L;
    given(repository.findById(id)).willReturn(Optional.empty());

    // When
    final var error = catchThrowable(() -> service.getUserById(id));

    // Then
    assertThat(error)
        .isInstanceOf(ResourceNotFoundException.class)
        .hasMessage("User with ID %s was not found.", id);
    then(persistenceMapper).shouldHaveNoInteractions();
  }

  @ParameterizedTest
  @ValueSource(strings = {"01234567890", "012.345.678-90"})
  @DisplayName("Should find the user by CPF with or without punctuation and preserve leading zeros")
  void shouldFindUserByCpf(String cpf) {
    // Given
    final var normalizedCpf = "01234567890";
    final var entity = new UserJpaEntity.Builder().id(1L).build();
    final var expected = new User.Builder().id(1L).build();
    given(repository.findByCpf(normalizedCpf)).willReturn(Optional.of(entity));
    given(persistenceMapper.toDomain(entity)).willReturn(expected);

    // When
    final var result = service.getUserByCpf(cpf);

    // Then
    assertThat(result).isSameAs(expected);
    then(persistenceMapper).should().toDomain(entity);
  }

  @ParameterizedTest
  @ValueSource(strings = {"52998224725", "529.982.247-25"})
  @DisplayName("Should throw when no user matches the CPF with or without punctuation")
  void shouldFailWhenCpfDoesNotExist(String cpf) {
    // Given
    given(repository.findByCpf("52998224725")).willReturn(Optional.empty());

    // When
    final var error = catchThrowable(() -> service.getUserByCpf(cpf));

    // Then
    assertThat(error)
        .isInstanceOf(ResourceNotFoundException.class)
        .hasMessage("User with CPF %s was not found.", cpf);
    then(persistenceMapper).shouldHaveNoInteractions();
  }

  @ParameterizedTest
  @ValueSource(strings = {"04252011000110", "04.252.011/0001-10"})
  @DisplayName(
      "Should find the user by CNPJ with or without punctuation and preserve leading zeros")
  void shouldFindUserByCnpj(String cnpj) {
    // Given
    final var normalizedCnpj = "04252011000110";
    final var entity = new UserJpaEntity.Builder().id(1L).build();
    final var expected = new User.Builder().id(1L).build();
    given(repository.findByCnpj(normalizedCnpj)).willReturn(Optional.of(entity));
    given(persistenceMapper.toDomain(entity)).willReturn(expected);

    // When
    final var result = service.getUserByCnpj(cnpj);

    // Then
    assertThat(result).isSameAs(expected);
    then(persistenceMapper).should().toDomain(entity);
  }

  @ParameterizedTest
  @ValueSource(strings = {"64257031000105", "64.257.031/0001-05"})
  @DisplayName("Should throw when no user matches the CNPJ with or without punctuation")
  void shouldFailWhenCnpjDoesNotExist(String cnpj) {
    // Given
    given(repository.findByCnpj("64257031000105")).willReturn(Optional.empty());

    // When
    final var error = catchThrowable(() -> service.getUserByCnpj(cnpj));

    // Then
    assertThat(error)
        .isInstanceOf(ResourceNotFoundException.class)
        .hasMessage("User with CNPJ %s was not found.", cnpj);
    then(persistenceMapper).shouldHaveNoInteractions();
  }

  @Test
  @DisplayName("Should fetch the requested page and return the mapped users")
  void shouldListUsers() {
    // Given
    final var pageable = PageRequest.of(1, 1, Sort.by("name"));
    final var entity = new UserJpaEntity.Builder().id(2L).build();
    final var user = new User.Builder().id(2L).build();
    final var entities = new PageImpl<>(List.of(entity), pageable, 3);
    final var expected = new PageImpl<>(List.of(user), pageable, 3);
    given(repository.findAll(pageable)).willReturn(entities);
    given(persistenceMapper.toDomain(entities)).willReturn(expected);

    // When
    final var result = service.listAll(pageable);

    // Then
    final var order = inOrder(repository, persistenceMapper);
    order.verify(repository).findAll(pageable);
    order.verify(persistenceMapper).toDomain(entities);
    assertThat(result).isSameAs(expected);
  }

  @Test
  @DisplayName("Should return an empty page when no users exist")
  void shouldListUsersWhenEmpty() {
    // Given
    final var pageable = PageRequest.of(0, 10);
    final var entities = Page.<UserJpaEntity>empty(pageable);
    final var expected = Page.<User>empty(pageable);
    given(repository.findAll(pageable)).willReturn(entities);
    given(persistenceMapper.toDomain(entities)).willReturn(expected);

    // When
    final var result = service.listAll(pageable);

    // Then
    assertThat(result).isSameAs(expected);
  }

  @Test
  @DisplayName("Should update the existing user and preserve identity, login, status, role and creation time")
  void shouldUpdateAndPersistUser() {
    // Given
    final var command =
        new UpdateUserCommand(
            "Natasha Romanoff",
            "52998224725",
            null,
            new Contact("11987654321"),
            new Address(
                "Avenida dos Vingadores",
                "616",
                null,
                "05417000",
                "Pinheiros",
                "São Paulo",
                State.SP));
    final var login = new LoginUserDetails("natasha.romanoff@example.com", "hashed-password");
    final var createdAt = LocalDateTime.of(2025, 1, 1, 12, 0);
    final var existing =
        new UserJpaEntity.Builder().id(1L).cpf(command.cpf()).createdAt(createdAt).build();
    final var original =
        new User.Builder()
            .id(1L)
            .cpf(command.cpf())
            .loginUserDetails(login)
            .active(false)
            .role(Role.ADMIN)
            .createdAt(createdAt)
            .build();
    given(repository.findById(1L)).willReturn(Optional.of(existing));
    given(persistenceMapper.toDomain(existing)).willReturn(original);
    final var entity = new UserJpaEntity.Builder().build();
    final var saved = new UserJpaEntity.Builder().id(1L).build();
    final var expected = new User.Builder().id(1L).build();
    given(persistenceMapper.toEntity(any(User.class))).willReturn(entity);
    given(repository.saveAndFlush(entity)).willReturn(saved);
    given(persistenceMapper.toDomain(saved)).willReturn(expected);

    // When
    final var result = service.update(1L, command);

    // Then
    final var order = inOrder(persistenceMapper, repository);
    final var captor = ArgumentCaptor.forClass(User.class);
    order.verify(repository).findById(1L);
    order.verify(persistenceMapper).toDomain(existing);
    order.verify(persistenceMapper).toEntity(captor.capture());
    order.verify(repository).saveAndFlush(entity);
    order.verify(persistenceMapper).toDomain(saved);
    final var user = captor.getValue();
    assertThat(user.id()).isEqualTo(1L);
    assertThat(user.createdAt()).isEqualTo(createdAt);
    assertThat(user.updatedAt()).isEqualTo(original.updatedAt());
    assertThat(user.name()).isEqualTo(command.name());
    assertThat(user.cpf()).isEqualTo(command.cpf());
    assertThat(user.cnpj()).isNull();
    assertThat(user.contact()).isEqualTo(command.contact());
    assertThat(user.address()).isEqualTo(command.address());
    assertThat(user.loginUserDetails()).isEqualTo(login);
    assertThat(user.active()).isFalse();
    assertThat(user.role()).isEqualTo(Role.ADMIN);
    assertThat(result).isSameAs(expected);
    then(passwordEncoder).shouldHaveNoInteractions();
  }

  @ParameterizedTest
  @CsvSource({
    "49628173022, , , 64257036000138",
    ", 64257031000105, 52998224725, "
  })
  @DisplayName("Should reject changes to person type before saving")
  void shouldRejectPersonTypeChange(String cpf, String cnpj, String newCpf, String newCnpj) {
    // Given
    final var existing = new UserJpaEntity.Builder().id(1L).cpf(cpf).cnpj(cnpj).build();
    final var command = new UpdateUserCommand("Updated User", newCpf, newCnpj, null, null);
    given(repository.findById(1L)).willReturn(Optional.of(existing));
    given(persistenceMapper.toDomain(existing))
        .willReturn(User.builder().id(1L).cpf(cpf).cnpj(cnpj).build());

    // When
    final var error = catchThrowable(() -> service.update(1L, command));

    // Then
    assertThat(error)
        .isInstanceOf(ImmutableFieldException.class)
        .hasMessage("Person type cannot be changed.");
    then(repository).should().findById(1L);
    then(repository).shouldHaveNoMoreInteractions();
    then(persistenceMapper).should().toDomain(existing);
  }

  @Test
  @DisplayName("Should reject an update when the user does not exist")
  void shouldRejectUpdateForMissingUser(@Mock UpdateUserCommand command) {
    // Given
    given(repository.findById(42L)).willReturn(Optional.empty());

    // When
    final var error = catchThrowable(() -> service.update(42L, command));

    // Then
    assertThat(error)
        .isInstanceOf(ResourceNotFoundException.class)
        .hasMessage("User with ID 42 was not found.");
    then(repository).should().findById(42L);
    then(repository).shouldHaveNoMoreInteractions();
    then(persistenceMapper).shouldHaveNoInteractions();
  }
}
