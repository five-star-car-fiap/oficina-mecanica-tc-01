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
import br.com.xpto.user.application.UserService;
import br.com.xpto.user.domain.Address;
import br.com.xpto.user.domain.Contact;
import br.com.xpto.user.domain.State;
import br.com.xpto.user.domain.User;
import br.com.xpto.user.persistence.UserJpaEntity;
import br.com.xpto.user.persistence.UserJpaPersistenceMapper;
import br.com.xpto.user.persistence.UserJpaRepository;
import java.time.LocalDateTime;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
@DisplayName("UserService - Unit Tests")
class UserServiceTest {
  @Mock private UserJpaRepository repository;
  @Mock private UserJpaPersistenceMapper persistenceMapper;
  @InjectMocks private UserService service;

  @Test
  @DisplayName("Should map the new user, save it and return the persisted user")
  void shouldCreateAndPersistUser() {
    // Given
    final var command =
        new CreateUserCommand(
            "Natasha Romanoff",
            "52998224725",
            null,
            new Contact("11987654321", "natasha.romanoff@example.com"),
            new Address(
                "Avenida dos Vingadores",
                "616",
                null,
                "05417000",
                "Pinheiros",
                "São Paulo",
                State.SP));
    final var entity = new UserJpaEntity.Builder().build();
    final var saved = new UserJpaEntity.Builder().id(1L).build();
    final var expected = new User.Builder().id(1L).build();
    given(persistenceMapper.toEntity(any(User.class))).willReturn(entity);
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

  @Test
  @DisplayName("Should map the user found by CPF")
  void shouldFindUserByCpf() {
    // Given
    final var cpf = "52998224725";
    final var entity = new UserJpaEntity.Builder().id(1L).build();
    final var expected = new User.Builder().id(1L).build();
    given(repository.findByCpf(cpf)).willReturn(Optional.of(entity));
    given(persistenceMapper.toDomain(entity)).willReturn(expected);

    // When
    final var result = service.getUserByCpf(cpf);

    // Then
    assertThat(result).isSameAs(expected);
    then(persistenceMapper).should().toDomain(entity);
  }

  @Test
  @DisplayName("Should throw when no user matches the CPF")
  void shouldFailWhenCpfDoesNotExist() {
    // Given
    final var cpf = "52998224725";
    given(repository.findByCpf(cpf)).willReturn(Optional.empty());

    // When
    final var error = catchThrowable(() -> service.getUserByCpf(cpf));

    // Then
    assertThat(error)
        .isInstanceOf(ResourceNotFoundException.class)
        .hasMessage("User with CPF %s was not found.", cpf);
    then(persistenceMapper).shouldHaveNoInteractions();
  }

  @Test
  @DisplayName("Should map the user found by CNPJ")
  void shouldFindUserByCnpj() {
    // Given
    final var cnpj = "64257031000105";
    final var entity = new UserJpaEntity.Builder().id(1L).build();
    final var expected = new User.Builder().id(1L).build();
    given(repository.findByCnpj(cnpj)).willReturn(Optional.of(entity));
    given(persistenceMapper.toDomain(entity)).willReturn(expected);

    // When
    final var result = service.getUserByCnpj(cnpj);

    // Then
    assertThat(result).isSameAs(expected);
    then(persistenceMapper).should().toDomain(entity);
  }

  @Test
  @DisplayName("Should throw when no user matches the CNPJ")
  void shouldFailWhenCnpjDoesNotExist() {
    // Given
    final var cnpj = "64257031000105";
    given(repository.findByCnpj(cnpj)).willReturn(Optional.empty());

    // When
    final var error = catchThrowable(() -> service.getUserByCnpj(cnpj));

    // Then
    assertThat(error)
        .isInstanceOf(ResourceNotFoundException.class)
        .hasMessage("User with CNPJ %s was not found.", cnpj);
    then(persistenceMapper).shouldHaveNoInteractions();
  }

  @Test
  @DisplayName("Should update the existing user and preserve identity and creation time")
  void shouldUpdateAndPersistUser() {
    // Given
    final var command =
        new CreateUserCommand(
            "Natasha Romanoff",
            "52998224725",
            null,
            new Contact("11987654321", "natasha.romanoff@example.com"),
            new Address(
                "Avenida dos Vingadores",
                "616",
                null,
                "05417000",
                "Pinheiros",
                "São Paulo",
                State.SP));
    final var createdAt = LocalDateTime.of(2025, 1, 1, 12, 0);
    final var existing =
        new UserJpaEntity.Builder().id(1L).cpf(command.cpf()).createdAt(createdAt).build();
    given(repository.findById(1L)).willReturn(Optional.of(existing));
    final var entity = new UserJpaEntity.Builder().build();
    final var saved = new UserJpaEntity.Builder().id(1L).build();
    final var expected = new User.Builder().id(1L).build();
    given(persistenceMapper.toEntity(any(User.class))).willReturn(entity);
    given(repository.save(entity)).willReturn(saved);
    given(persistenceMapper.toDomain(saved)).willReturn(expected);

    // When
    final var result = service.update(1L, command);

    // Then
    final var order = inOrder(persistenceMapper, repository);
    final var captor = ArgumentCaptor.forClass(User.class);
    order.verify(repository).findById(1L);
    order.verify(persistenceMapper).toEntity(captor.capture());
    order.verify(repository).save(entity);
    order.verify(persistenceMapper).toDomain(saved);
    final var user = captor.getValue();
    assertThat(user.id()).isEqualTo(1L);
    assertThat(user.createdAt()).isEqualTo(createdAt);
    assertThat(user.updatedAt()).isNotNull();
    assertThat(user.name()).isEqualTo(command.name());
    assertThat(user.cpf()).isEqualTo(command.cpf());
    assertThat(user.cnpj()).isNull();
    assertThat(user.contact()).isEqualTo(command.contact());
    assertThat(user.address()).isEqualTo(command.address());
    assertThat(result).isSameAs(expected);
  }

  @ParameterizedTest
  @CsvSource({
    "49628173022, , 52998224725, ",
    ", 64257031000105, , 64257036000138",
    "49628173022, , , 64257036000138",
    ", 64257031000105, 52998224725, "
  })
  @DisplayName("Should reject changes to document number or type before saving")
  void shouldRejectDocumentChange(String cpf, String cnpj, String newCpf, String newCnpj) {
    // Given
    final var existing = new UserJpaEntity.Builder().id(1L).cpf(cpf).cnpj(cnpj).build();
    final var command = new CreateUserCommand("Updated User", newCpf, newCnpj, null, null);
    given(repository.findById(1L)).willReturn(Optional.of(existing));

    // When
    final var error = catchThrowable(() -> service.update(1L, command));

    // Then
    assertThat(error)
        .isInstanceOf(ImmutableFieldException.class)
        .hasMessage("CPF or CNPJ cannot be changed.");
    then(repository).should().findById(1L);
    then(repository).shouldHaveNoMoreInteractions();
    then(persistenceMapper).shouldHaveNoInteractions();
  }

  @Test
  @DisplayName("Should reject an update when the user does not exist")
  void shouldRejectUpdateForMissingUser(@Mock CreateUserCommand command) {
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
